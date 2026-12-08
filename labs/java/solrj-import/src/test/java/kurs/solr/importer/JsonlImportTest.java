package kurs.solr.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.common.SolrInputDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

class JsonlImportTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    static final String USER_LINE = "{\"id\": \"u-0001\", \"vorname\": \"Felix\", \"nachname\": \"Hartmann\", "
            + "\"email\": \"felix.hartmann@example.org\", \"abteilung\": \"Personal\", \"standort\": \"München\", "
            + "\"rollen\": [\"Leser\", \"Redaktion\"], \"eintritt\": \"2006-12-12T00:00:00Z\", \"aktiv\": true, "
            + "\"sprachen\": [\"de\", \"en\"]}";

    @Test
    void usesDefaultUrlWithoutVariable() {
        assertEquals("http://localhost:8983/solr", JsonlImport.baseUrl(null));
        assertEquals("http://localhost:9083/solr", JsonlImport.baseUrl("http://localhost:9083/solr/"));
    }

    @Test
    void mapsUserLineWithJavaTypes() throws Exception {
        SolrInputDocument doc = JsonlImport.toUserDocument(JSON.readTree(USER_LINE));
        assertEquals("u-0001", doc.getFieldValue("id"));
        assertEquals("München", doc.getFieldValue("standort"));
        assertEquals(List.of("Leser", "Redaktion"), List.copyOf(doc.getFieldValues("rollen")));
        assertEquals(Date.from(Instant.parse("2006-12-12T00:00:00Z")), doc.getFieldValue("eintritt"));
        assertEquals(Boolean.TRUE, doc.getFieldValue("aktiv"));
        assertEquals(10, doc.getFieldNames().size());
    }

    @Test
    void rejectsUnknownCore() {
        assertThrows(IllegalArgumentException.class, () -> JsonlImport.mappingFor("produkte"));
    }

    @Test
    void findsDataFiles() {
        assertTrue(Files.isRegularFile(JsonlImport.findDataFile("user.jsonl")));
        assertTrue(Files.isRegularFile(JsonlImport.findDataFile("seiten.jsonl")));
    }

    // TODO: Ihre Lösung

    /** Läuft nur, wenn SOLR_URL gesetzt ist, damit mvn verify auch ohne Solr grün ist. */
    @Test
    @EnabledIfEnvironmentVariable(named = "SOLR_URL", matches = ".+")
    void importsAllUsers() throws Exception {
        try (SolrClient client = JsonlImport.createClient(JsonlImport.baseUrl(System.getenv("SOLR_URL")))) {
            JsonlImport.Result result = JsonlImport.importFile(client, "user",
                    JsonlImport.findDataFile("user.jsonl"), JsonlImport.mappingFor("user"));
            assertEquals(new JsonlImport.Result(2000, 4), result);
            assertEquals(2000, JsonlImport.count(client, "user", "*:*"));
        }
    }
}
