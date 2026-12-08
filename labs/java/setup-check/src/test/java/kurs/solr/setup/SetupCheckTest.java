package kurs.solr.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.apache.solr.client.solrj.SolrClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class SetupCheckTest {

    @Test
    void usesDefaultUrlWithoutVariable() {
        assertEquals("http://localhost:8983/solr", SetupCheck.baseUrl(null));
        assertEquals("http://localhost:8983/solr", SetupCheck.baseUrl(" "));
    }

    @Test
    void usesVariableWithoutTrailingSlash() {
        assertEquals("http://localhost:28983/solr", SetupCheck.baseUrl("http://localhost:28983/solr/"));
    }

    /** Läuft nur, wenn SOLR_URL gesetzt ist, damit mvn verify auch ohne Solr grün ist. */
    @Test
    @EnabledIfEnvironmentVariable(named = "SOLR_URL", matches = ".+")
    void bothCoresAnswer() throws Exception {
        try (SolrClient client = SetupCheck.createClient(SetupCheck.baseUrl(System.getenv("SOLR_URL")))) {
            for (String core : SetupCheck.CORES) {
                assertTrue(SetupCheck.checkCore(client, core) >= 0, core);
            }
        }
    }
}
