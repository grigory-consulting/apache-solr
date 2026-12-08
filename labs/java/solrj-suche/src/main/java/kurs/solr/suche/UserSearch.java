package kurs.solr.suche;

import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.HttpJdkSolrClient;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrException;

/**
 * Abfrage auf dem Core user, Treffer als {@link User}-Objekte.
 *
 * <p>Start aus {@code labs/java}: {@code mvn -q -pl solrj-suche compile exec:java}. Eine eigene Abfrage
 * geht als Argument mit: {@code mvn -q -pl solrj-suche compile exec:java "-Dexec.args=nachname:Weiß"}.
 */
public class UserSearch {

    static final String DEFAULT_URL = "http://localhost:8983/solr";
    static final String CORE = "user";

    public static void main(String[] args) throws Exception {
        String q = args.length > 0 ? String.join(" ", args) : "rollen:Teamleitung";
        String baseUrl = baseUrl(System.getenv("SOLR_URL"));
        System.out.println("Solr: " + baseUrl);

        try (SolrClient client = createClient(baseUrl)) {
            QueryResponse response = client.query(CORE, buildQuery(q));
            List<User> users = response.getBeans(User.class);
            System.out.printf("Abfrage %s: %d Treffer, die ersten %d:%n",
                    q, response.getResults().getNumFound(), users.size());
            for (User user : users) {
                System.out.println("  " + format(user));
            }
        } catch (SolrServerException e) {
            System.out.println("FEHLER keine Verbindung zu Solr: " + e.getMessage());
            System.exit(1);
        } catch (SolrException e) {
            // Solr hat geantwortet, aber den Request abgelehnt, z. B. 400 bei einem unbekannten Feld
            System.out.println("FEHLER " + e.code() + ": " + e.getMessage());
            System.exit(1);
        }
    }

    /** Aktive Personen in Konstanz zur Abfrage q, die mit dem frühesten Eintritt zuerst. */
    static SolrQuery buildQuery(String q) {
        return new SolrQuery(q)
                .addFilterQuery("standort:Konstanz")
                .addFilterQuery("aktiv:true")
                .addSort("eintritt", SolrQuery.ORDER.asc)
                .setRows(5);
    }

    static String format(User user) {
        return String.format("%s  %-24s %-12s %s  %s", user.id, user.vorname + " " + user.nachname,
                user.abteilung, user.eintritt.toInstant().atZone(ZoneOffset.UTC).toLocalDate(), user.rollen);
    }

    static SolrClient createClient(String baseUrl) {
        return new HttpJdkSolrClient.Builder(baseUrl)
                .withConnectionTimeout(5, TimeUnit.SECONDS)
                .withRequestTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /** Basis-URL aus der Umgebungsvariable, sonst der Standardwert; ohne Schrägstrich am Ende. */
    static String baseUrl(String fromEnvironment) {
        String url = (fromEnvironment == null || fromEnvironment.isBlank()) ? DEFAULT_URL : fromEnvironment.trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
