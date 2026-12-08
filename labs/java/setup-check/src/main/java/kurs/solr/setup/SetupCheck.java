package kurs.solr.setup;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.client.solrj.response.SolrPingResponse;

/**
 * Prüft die Verbindung zu Solr: Ping und eine *:*-Abfrage auf den Cores seiten und user.
 *
 * <p>Start: {@code mvn -q -pl setup-check compile exec:java}. Die Basis-URL endet auf {@code /solr} und
 * lässt sich über die Umgebungsvariable {@code SOLR_URL} überschreiben.
 */
public class SetupCheck {

    static final String DEFAULT_URL = "http://localhost:8983/solr";
    static final List<String> CORES = List.of("seiten", "user");

    public static void main(String[] args) throws Exception {
        String baseUrl = baseUrl(System.getenv("SOLR_URL"));
        System.out.println("Solr: " + baseUrl);
        boolean allOk = true;
        try (SolrClient client = createClient(baseUrl)) {
            for (String core : CORES) {
                try {
                    long numFound = checkCore(client, core);
                    System.out.printf("OK    %-8s %d Dokumente%n", core, numFound);
                } catch (Exception e) {
                    allOk = false;
                    System.out.printf("FEHLER %-8s %s%n", core, describe(e));
                }
            }
        }
        System.out.println(allOk ? "Setup-Check bestanden" : "Setup-Check fehlgeschlagen");
        if (!allOk) {
            System.exit(1);
        }
    }

    /** Fehlertext mit der eigentlichen Ursache (z. B. ConnectException statt SolrServerException). */
    static String describe(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause == error ? error.toString() : error.getClass().getSimpleName() + ": " + cause;
    }

    /** Basis-URL aus der Umgebungsvariable, sonst der Standardwert; ohne Schrägstrich am Ende. */
    static String baseUrl(String fromEnvironment) {
        String url = (fromEnvironment == null || fromEnvironment.isBlank()) ? DEFAULT_URL : fromEnvironment.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    static SolrClient createClient(String baseUrl) {
        // HttpJdkSolrClient nutzt den HTTP-Client des JDK und steckt im Basisartefakt solr-solrj
        return new HttpJdkSolrClient.Builder(baseUrl)
                .withConnectionTimeout(5, TimeUnit.SECONDS)
                .withRequestTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /** Pingt den Core an und gibt die Anzahl der Dokumente aus einer *:*-Abfrage zurück. */
    static long checkCore(SolrClient client, String core) throws Exception {
        SolrPingResponse ping = client.ping(core);
        if (ping.getStatus() != 0) {
            throw new IllegalStateException("Ping meldet Status " + ping.getStatus());
        }
        QueryResponse response = client.query(core, new SolrQuery("*:*").setRows(0));
        return response.getResults().getNumFound();
    }
}
