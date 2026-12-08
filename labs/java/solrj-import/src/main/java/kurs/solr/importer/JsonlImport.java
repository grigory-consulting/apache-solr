package kurs.solr.importer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.common.SolrException;
import org.apache.solr.common.SolrInputDocument;

/**
 * Importprogramm: liest eine JSON-Lines-Datei aus {@code labs/data/} und indexiert sie in Batches.
 *
 * <p>Start aus {@code labs/java}: {@code mvn -q -pl solrj-import compile exec:java} importiert den Core
 * {@code user}, {@code mvn -q -pl solrj-import compile exec:java "-Dexec.args=seiten"} den Core
 * {@code seiten}. Die Basis-URL endet auf {@code /solr} und lässt sich über die Umgebungsvariable
 * {@code SOLR_URL} überschreiben.
 */
public class JsonlImport {

    static final String DEFAULT_URL = "http://localhost:8983/solr";
    static final int BATCH_SIZE = 500;

    private static final ObjectMapper JSON = new ObjectMapper();

    /** Ergebnis eines Imports: gelesene Dokumente und gesendete Batches. */
    record Result(int documents, int batches) {}

    public static void main(String[] args) throws Exception {
        String core = args.length > 0 ? args[0] : "user";
        Function<JsonNode, SolrInputDocument> mapping = mappingFor(core);
        Path file = findDataFile(core + ".jsonl");
        String baseUrl = baseUrl(System.getenv("SOLR_URL"));
        System.out.println("Solr: " + baseUrl);
        System.out.println("Datei: " + file);

        try (SolrClient client = createClient(baseUrl)) {
            Result result = importFile(client, core, file, mapping);
            long numFound = count(client, core, "*:*");
            System.out.printf("Core %s: %d Dokumente in %d Batches gesendet, Solr zählt %d Dokumente%n",
                    core, result.documents(), result.batches(), numFound);
            // Kontrollzählungen gegen die Kennzahlen der Daten: fehlt ein Feld in der Abbildung, weicht die Zahl ab
            for (Map.Entry<String, String> control : controlQueries(core).entrySet()) {
                System.out.printf("  %-45s %5d%n", control.getKey(), count(client, core, control.getValue()));
            }
        } catch (SolrServerException | SolrException e) {
            // SolrServerException: keine Verbindung; SolrException: Solr hat den Request abgelehnt
            System.out.println("FEHLER " + e.getMessage());
            System.exit(1);
        }
    }

    static SolrClient createClient(String baseUrl) {
        // HttpJdkSolrClient nutzt den HTTP-Client des JDK und steckt im Basisartefakt solr-solrj
        return new HttpJdkSolrClient.Builder(baseUrl)
                .withConnectionTimeout(5, TimeUnit.SECONDS)
                .withRequestTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Liest die Datei Zeile für Zeile, sammelt {@link #BATCH_SIZE} Dokumente und sendet sie mit einem
     * Request. Committet wird einmal am Ende, nicht nach jedem Batch.
     */
    static Result importFile(SolrClient client, String core, Path file,
            Function<JsonNode, SolrInputDocument> mapping) throws IOException, SolrServerException {
        int documents = 0;
        int batches = 0;
        List<SolrInputDocument> batch = new ArrayList<>(BATCH_SIZE);
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                batch.add(mapping.apply(JSON.readTree(line)));
                documents++;
                if (batch.size() == BATCH_SIZE) {
                    client.add(core, batch);
                    batches++;
                    batch = new ArrayList<>(BATCH_SIZE);
                }
            }
        }
        if (!batch.isEmpty()) {
            client.add(core, batch);
            batches++;
        }
        client.commit(core);
        return new Result(documents, batches);
    }

    static Function<JsonNode, SolrInputDocument> mappingFor(String core) {
        return switch (core) {
            case "user" -> JsonlImport::toUserDocument;
            case "seiten" -> JsonlImport::toSeitenDocument;
            default -> throw new IllegalArgumentException("Unbekannter Core: " + core + " (erlaubt: user, seiten)");
        };
    }

    /** Bildet eine Zeile aus user.jsonl auf ein Solr-Dokument ab, Feld für Feld mit passendem Java-Typ. */
    static SolrInputDocument toUserDocument(JsonNode json) {
        SolrInputDocument doc = new SolrInputDocument();
        doc.addField("id", json.get("id").asText());
        doc.addField("vorname", json.get("vorname").asText());
        doc.addField("nachname", json.get("nachname").asText());
        doc.addField("email", json.get("email").asText());
        doc.addField("abteilung", json.get("abteilung").asText());
        doc.addField("standort", json.get("standort").asText());
        addAll(doc, "rollen", json.get("rollen"));
        doc.addField("eintritt", toDate(json.get("eintritt")));
        doc.addField("aktiv", json.get("aktiv").asBoolean());
        addAll(doc, "sprachen", json.get("sprachen"));
        return doc;
    }

    /**
     * Übung 2: Bildet eine Zeile aus seiten.jsonl auf ein Solr-Dokument ab. Felder: id, titel,
     * einleitung, text, url, sprache (Text), kategorien und kategorie_pfad (Listen), geaendert_am
     * (Datum), laenge (Zahl), ort (Text "lat,lon", nur bei einem Teil der Artikel vorhanden).
     */
    static SolrInputDocument toSeitenDocument(JsonNode json) {
        // TODO: Ihre Lösung
        throw new UnsupportedOperationException("Übung 2: Abbildung für seiten fehlt noch");
    }

    /** Fügt jeden Wert einer JSON-Liste als eigenen Wert des mehrwertigen Felds hinzu. */
    static void addAll(SolrInputDocument doc, String field, JsonNode values) {
        for (JsonNode value : values) {
            doc.addField(field, value.asText());
        }
    }

    /** Datum im Format 2006-12-12T00:00:00Z als java.util.Date, den SolrJ als Datum überträgt. */
    static Date toDate(JsonNode value) {
        return Date.from(Instant.parse(value.asText()));
    }

    /** Kontrollabfragen je Core mit Beschriftung; die Sollwerte stehen in labs/data/README.md. */
    static Map<String, String> controlQueries(String core) {
        Map<String, String> queries = new LinkedHashMap<>();
        if (core.equals("user")) {
            queries.put("nicht aktiv (aktiv:false)", "aktiv:false");
            queries.put("Rolle Administration", "rollen:Administration");
            queries.put("Eintritt ab 2020", "eintritt:[2020-01-01T00:00:00Z TO *]");
        } else {
            queries.put("englisch (sprache:en)", "sprache:en");
            queries.put("Themenfeld Informatik", "kategorie_pfad:\"0/Informatik\"");
            queries.put("mit Koordinate (ort)", "ort:[-90,-180 TO 90,180]");
            queries.put("geändert ab 2026", "geaendert_am:[2026-01-01T00:00:00Z TO *]");
            queries.put("länger als 10.000 Zeichen", "laenge:[10001 TO *]");
        }
        return queries;
    }

    static long count(SolrClient client, String core, String query) throws IOException, SolrServerException {
        return client.query(core, new SolrQuery(query).setRows(0)).getResults().getNumFound();
    }

    /** Sucht data/&lt;name&gt; im aktuellen Ordner und in den Ordnern darüber (Trainer- und Teilnehmerfassung). */
    static Path findDataFile(String name) {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            Path candidate = dir.resolve("data").resolve(name);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("data/" + name + " nicht gefunden (gesucht ab " + Path.of("").toAbsolutePath() + ")");
    }

    /** Basis-URL aus der Umgebungsvariable, sonst der Standardwert; ohne Schrägstrich am Ende. */
    static String baseUrl(String fromEnvironment) {
        String url = (fromEnvironment == null || fromEnvironment.isBlank()) ? DEFAULT_URL : fromEnvironment.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
