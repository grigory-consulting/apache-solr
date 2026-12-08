package kurs.solr.relevanz;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.apache.solr.common.params.ModifiableSolrParams;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NdcgTest {

    /**
     * Von Hand nachgerechnet. Bewertet sind a = 3, b = 2, c = 1, die Trefferliste lautet b, x, a.
     * DCG   = 2 / log2(2) + 0 / log2(3) + 3 / log2(4) = 2 + 0 + 1,5 = 3,5
     * IDCG  = 3 / log2(2) + 2 / log2(3) + 1 / log2(4) = 3 + 1,26186 + 0,5 = 4,76186
     * nDCG  = 3,5 / 4,76186 = 0,73501
     */
    @Test
    void handCalculatedExample() {
        Map<String, Integer> grades = Map.of("a", 3, "b", 2, "c", 1);
        assertEquals(0.73501, Ndcg.atK(List.of("b", "x", "a"), grades, 10), 1e-5);
    }

    @Test
    void idealOrderGivesOne() {
        Map<String, Integer> grades = Map.of("a", 3, "b", 2, "c", 1);
        assertEquals(1.0, Ndcg.atK(List.of("a", "b", "c", "x"), grades, 10), 1e-12);
    }

    @Test
    void emptyResultGivesZero() {
        assertEquals(0.0, Ndcg.atK(List.of(), Map.of("a", 3), 10), 1e-12);
    }

    /** Ein relevantes Dokument auf Platz 11 zählt bei k = 10 nicht mehr. */
    @Test
    void ignoresRanksBeyondK() {
        List<String> ranking = List.of("x1", "x2", "x3", "x4", "x5", "x6", "x7", "x8", "x9", "x10", "a");
        assertEquals(0.0, Ndcg.atK(ranking, Map.of("a", 3), 10), 1e-12);
    }

    @Test
    void readsRepeatedParametersAndSkipsComments(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("parameter.txt");
        Files.writeString(file, "# Kommentar\n\nqf=titel^5 text\nmm=2<75%\nbq=sprache:de^2\nbq=titel:See\n");
        ModifiableSolrParams params = RelevanceMeasurement.readParameters(file);
        assertEquals("titel^5 text", params.get("qf"));
        assertEquals("2<75%", params.get("mm"));
        assertEquals(List.of("sprache:de^2", "titel:See"), List.of(params.getParams("bq")));
    }
}
