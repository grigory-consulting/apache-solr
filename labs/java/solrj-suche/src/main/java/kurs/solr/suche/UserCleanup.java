package kurs.solr.suche;

import java.io.IOException;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.request.SolrQuery;

/**
 * Übung 1: Löschen nach Abfrage. Entfernt alle Personen, die nicht mehr aktiv sind, und zählt
 * vorher und nachher.
 *
 * <p>Start aus {@code labs/java}:
 * {@code mvn -q -pl solrj-suche compile exec:java "-Dexec.mainClass=kurs.solr.suche.UserCleanup"}.
 */
public class UserCleanup {

    static final String QUERY = "aktiv:false";

    public static void main(String[] args) throws Exception {
        String baseUrl = UserSearch.baseUrl(System.getenv("SOLR_URL"));
        System.out.println("Solr: " + baseUrl);
        try (SolrClient client = UserSearch.createClient(baseUrl)) {
            System.out.printf("Treffer für %s vor dem Löschen: %d%n", QUERY, count(client, QUERY));
            deleteMatching(client, QUERY);
            System.out.printf("Treffer für %s nach dem Löschen: %d%n", QUERY, count(client, QUERY));
            System.out.printf("Dokumente im Core %s: %d%n", UserSearch.CORE, count(client, "*:*"));
        }
    }

    /** Löscht alle Dokumente im Core user, auf die die Abfrage passt, und macht das Ergebnis sichtbar. */
    static void deleteMatching(SolrClient client, String query) throws IOException, SolrServerException {
        // TODO: Ihre Lösung
    }

    static long count(SolrClient client, String query) throws IOException, SolrServerException {
        return client.query(UserSearch.CORE, new SolrQuery(query).setRows(0)).getResults().getNumFound();
    }
}
