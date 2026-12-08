package kurs.solr.relevanz;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Normalized Discounted Cumulative Gain (nDCG) über die ersten k Treffer.
 *
 * <p>DCG@k = Summe über die Plätze i = 1 bis k von rel(i) / log2(i + 1). rel(i) ist die
 * Bewertung des Dokuments auf Platz i (3, 2, 1), nicht bewertete Dokumente zählen 0. Der
 * Gewinn ist linear (Form von trec_eval). nDCG@k = DCG@k der Trefferliste geteilt durch DCG@k
 * der idealen Reihenfolge aller bewerteten Dokumente. Werte liegen zwischen 0 und 1.
 */
public final class Ndcg {

    private Ndcg() {
    }

    /**
     * @param ranking Dokument-IDs in der Reihenfolge der Trefferliste
     * @param grades Bewertung je Dokument-ID (nur relevante Dokumente)
     * @param k Anzahl der berücksichtigten Plätze
     */
    public static double atK(List<String> ranking, Map<String, Integer> grades, int k) {
        List<Integer> actual = ranking.stream().limit(k).map(id -> grades.getOrDefault(id, 0)).toList();
        List<Integer> ideal = grades.values().stream().sorted(Comparator.reverseOrder()).limit(k).toList();
        double idealDcg = dcg(ideal);
        return idealDcg == 0 ? 0 : dcg(actual) / idealDcg;
    }

    /** DCG einer Folge von Bewertungen, Platz 1 zuerst. */
    static double dcg(List<Integer> gains) {
        double sum = 0;
        for (int i = 0; i < gains.size(); i++) {
            // Platz i + 1 wird mit log2(i + 2) abgewertet
            sum += gains.get(i) / (Math.log(i + 2) / Math.log(2));
        }
        return sum;
    }
}
