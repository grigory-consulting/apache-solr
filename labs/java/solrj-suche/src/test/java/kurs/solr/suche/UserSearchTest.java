package kurs.solr.suche;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.beans.DocumentObjectBinder;
import org.apache.solr.client.solrj.request.SolrQuery;
import org.apache.solr.common.SolrDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class UserSearchTest {

    @Test
    void usesDefaultUrlWithoutVariable() {
        assertEquals("http://localhost:8983/solr", UserSearch.baseUrl(null));
        assertEquals("http://localhost:9083/solr", UserSearch.baseUrl("http://localhost:9083/solr/"));
    }

    /** Dieselbe Bindung, die QueryResponse.getBeans() nutzt, hier ohne Solr an einem selbst gebauten Dokument. */
    @Test
    void bindsSolrDocumentToUser() {
        SolrDocument doc = new SolrDocument();
        doc.setField("id", "u-0001");
        doc.setField("vorname", "Felix");
        doc.setField("nachname", "Hartmann");
        doc.setField("rollen", List.of("Leser", "Redaktion"));
        doc.setField("eintritt", Date.from(Instant.parse("2006-12-12T00:00:00Z")));
        doc.setField("aktiv", true);
        doc.setField("name", "nicht im Bean");

        User user = new DocumentObjectBinder().getBean(User.class, doc);
        assertEquals("Hartmann", user.nachname);
        assertEquals(List.of("Leser", "Redaktion"), user.rollen);
        assertEquals(Boolean.TRUE, user.aktiv);
        assertTrue(UserSearch.format(user).contains("2006-12-12"));
    }

    @Test
    void buildsQueryWithFiltersAndSort() {
        SolrQuery query = UserSearch.buildQuery("rollen:Teamleitung");
        assertEquals("rollen:Teamleitung", query.getQuery());
        assertArrayEquals(new String[] {"standort:Konstanz", "aktiv:true"}, query.getFilterQueries());
        assertEquals("eintritt asc", query.getSortField());
        assertEquals(5, query.getRows());
    }

    /** Läuft nur, wenn SOLR_URL gesetzt ist, damit mvn verify auch ohne Solr grün ist. */
    @Test
    @EnabledIfEnvironmentVariable(named = "SOLR_URL", matches = ".+")
    void returnsUsersAsBeans() throws Exception {
        try (SolrClient client = UserSearch.createClient(UserSearch.baseUrl(System.getenv("SOLR_URL")))) {
            List<User> users = client.query(UserSearch.CORE, UserSearch.buildQuery("*:*")).getBeans(User.class);
            for (User user : users) {
                assertNotNull(user.id);
                assertEquals("Konstanz", user.standort);
                assertNotNull(user.eintritt);
            }
        }
    }
}
