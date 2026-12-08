package kurs.solr.relevanz;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.QueryRequest;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.params.ModifiableSolrParams;

/**
 * Stellt die bewerteten Abfragen aus {@code judgements.csv} mit den Parametern aus
 * {@code parameter.txt} gegen den Core seiten und gibt nDCG@10 je Abfrage und im Mittel aus.
 *
 * <p>Start im Ordner {@code labs/java}: {@code mvn -q -pl relevanz-messung compile exec:java}. Die
 * Basis-URL endet auf {@code /solr} und lässt sich über die Umgebungsvariable {@code SOLR_URL}
 * überschreiben. {@code judgements.csv} sucht das Programm im Ordner {@code data} neben einem
 * der übergeordneten Ordner der Parameterdatei (also {@code labs/data}).
 */
public class RelevanceMeasurement {

    static final String DEFAULT_URL = "http://localhost:8983/solr";
    static final String CORE = "seiten";
    static final int K = 10;
    static final String HANDLER_KEY = "handler";

    public static void main(String[] args) throws Exception {
        Path parameterFile = Path.of(args.length > 0 ? args[0] : "parameter.txt").toAbsolutePath();
        Path judgementsFile = findJudgements(parameterFile.getParent());
        Map<String, Map<String, Integer>> judgements = readJudgements(judgementsFile);
        ModifiableSolrParams params = readParameters(parameterFile);
        String handler = params.get(HANDLER_KEY, "/select");
        params.remove(HANDLER_KEY);
        String baseUrl = baseUrl(System.getenv("SOLR_URL"));

        System.out.println("Solr:      " + baseUrl + "/" + CORE + handler);
        System.out.println("Parameter: " + parameterFile);
        params.getParameterNames().forEach(name -> {
            for (String value : params.getParams(name)) {
                System.out.println("           " + name + "=" + value);
            }
        });
        System.out.println();
        System.out.println("nDCG@10  Bewertung der Plätze 1 bis 10   Abfrage");

        double sum = 0;
        try (SolrClient client = createClient(baseUrl)) {
            for (Map.Entry<String, Map<String, Integer>> entry : judgements.entrySet()) {
                String query = entry.getKey();
                Map<String, Integer> grades = entry.getValue();
                List<String> ranking = search(client, handler, params, query);
                double ndcg = Ndcg.atK(ranking, grades, K);
                sum += ndcg;
                System.out.printf(Locale.GERMANY, "%6.3f   %-32s %s%n", ndcg, gradeLine(ranking, grades), query);
            }
        }
        System.out.println();
        System.out.printf(Locale.GERMANY, "Mittel nDCG@10 über %d Abfragen: %.3f%n", judgements.size(), sum / judgements.size());
    }

    static SolrClient createClient(String baseUrl) {
        return new HttpJdkSolrClient.Builder(baseUrl)
                .withConnectionTimeout(5, TimeUnit.SECONDS)
                .withRequestTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /** Stellt eine Abfrage und gibt die IDs der ersten K Treffer zurück. */
    static List<String> search(SolrClient client, String handler, ModifiableSolrParams params, String query)
            throws Exception {
        ModifiableSolrParams request = new ModifiableSolrParams(params);
        request.set("q", query);
        request.set("rows", K);
        request.set("fl", "id");
        QueryResponse response = new QueryRequest(handler, request).process(client, CORE);
        List<String> ids = new ArrayList<>();
        for (SolrDocument doc : response.getResults()) {
            ids.add((String) doc.getFieldValue("id"));
        }
        return ids;
    }

    /** Bewertungen der Treffer als Ziffern, "." für nicht bewertete Dokumente, z. B. "3 . 2 . 1". */
    static String gradeLine(List<String> ranking, Map<String, Integer> grades) {
        List<String> marks = new ArrayList<>();
        for (String id : ranking) {
            Integer grade = grades.get(id);
            marks.add(grade == null ? "." : grade.toString());
        }
        return String.join(" ", marks);
    }

    /** Liest judgements.csv (abfrage,doc_id,relevanz,begruendung) in Dateireihenfolge. */
    static Map<String, Map<String, Integer>> readJudgements(Path file) throws IOException {
        Map<String, Map<String, Integer>> judgements = new LinkedHashMap<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split(",", 4);
            judgements.computeIfAbsent(columns[0], q -> new LinkedHashMap<>())
                    .put(columns[1], Integer.parseInt(columns[2]));
        }
        return judgements;
    }

    /** Liest Zeilen der Form name=wert; # leitet einen Kommentar ein, Namen dürfen sich wiederholen. */
    static ModifiableSolrParams readParameters(Path file) throws IOException {
        ModifiableSolrParams params = new ModifiableSolrParams();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int equals = trimmed.indexOf('=');
            if (equals < 1) {
                throw new IllegalArgumentException("Zeile ohne name=wert in " + file + ": " + line);
            }
            params.add(trimmed.substring(0, equals).trim(), trimmed.substring(equals + 1).trim());
        }
        return params;
    }

    /** Sucht data/judgements.csv in start und den übergeordneten Ordnern. */
    static Path findJudgements(Path start) {
        for (Path dir = start; dir != null; dir = dir.getParent()) {
            Path candidate = dir.resolve("data").resolve("judgements.csv");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("data/judgements.csv nicht gefunden oberhalb von " + start);
    }

    /** Basis-URL aus der Umgebungsvariable, sonst der Standardwert; ohne Schrägstrich am Ende. */
    static String baseUrl(String fromEnvironment) {
        String url = (fromEnvironment == null || fromEnvironment.isBlank()) ? DEFAULT_URL : fromEnvironment.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
