package ie.atu.sw;

import module java.base;
import java.util.concurrent.StructuredTaskScope;

/**
 * Searches the entire embeddings map to find the words most similar
 * to a given target vector.
 *
 * The metric is passed in through the constructor so this class does not
 * need to know which one is being used - it just calls compute().
 *
 * Virtual threads are used so that all comparisons can happen at the
 * same time rather than one after another.
 * Uses StructuredTaskScope (Java 25) with scope.fork() and scope.join()
 *
 * The MetricType is also stored so we know whether to sort ascending
 * or descending - cosine and dot product want highest score first,
 * but Euclidean distance wants lowest score first (smaller = closer).
 */
public class SimilaritySearch {

    private final Map<String, double[]> embeddings;
    private final SimilarityMetric metric;
    private final MetricType metricType;

    /**
     * Constructor - stores the embeddings, the metric, and the metric type.
     * Running time: O(1) - just stores three references and creates one
     * small metric object via create().
     *
     * @param embeddings the loaded word embeddings map
     * @param metricType the chosen metric type (used to decide sort direction)
     */
    public SimilaritySearch(Map<String, double[]> embeddings, MetricType metricType) {
        this.embeddings = embeddings;
        this.metricType = metricType;
        this.metric = metricType.create();
    }

    /**
     * Finds the top n most similar words to the target vector.
     * Every word gets its score computed concurrently using virtual threads.
     * Results are then sorted and trimmed to top-n.
     *
     * Sort direction depends on the metric:
     * - Cosine and dot product: descending (higher score = more similar)
     * - Euclidean distance: ascending (lower score = closer = more similar)
     *
     * Running time: O(n * d + n log n) where n = number of words and d = dimensions.
     * For each of the n words we do d operations to score it, then we sort
     * the n results at the end which is n log n. The n * d part is bigger
     * so overall it is O(n * d).
     *
     * @param target       the result vector we want to find similar words for
     * @param topN         how many results to return
     * @param excludeWords words from the original expression to skip in results
     * @return a list of formatted strings "word => score", sorted by similarity
     * @throws Exception if something goes wrong with the threads
     */
    public List<String> findTop(double[] target, int topN, Set<String> excludeWords) throws Exception {
        ConcurrentLinkedQueue<String> results = new ConcurrentLinkedQueue<>();

        // StructuredTaskScope opens a block of structured concurrency.
        // Every scope.fork(...) kicks off a new virtual thread that runs in parallel.
        // scope.join() waits here until every forked thread has finished.
        try (var scope = StructuredTaskScope.open()) {
            for (Map.Entry<String, double[]> entry : embeddings.entrySet()) {
                if (excludeWords.contains(entry.getKey())) continue;
                scope.fork(() -> {
                    double score = metric.compute(target, entry.getValue());
                    results.add(entry.getKey() + " => " + String.format("%.7f", score));
                    return null;
                });
            }
            scope.join(); // wait here until every forked thread has finished
        }

        List<String> sorted = new ArrayList<>(results);

        // For cosine and dot product, higher score = more similar, sort descending.
        // For Euclidean distance, lower score = closer, sort ascending.
        if (metricType.higherIsBetter()) {
            sorted.sort(new ScoreComparator());
        } else {
            sorted.sort(new ScoreComparator().reversed());
        }

        return sorted.subList(0, Math.min(topN, sorted.size()));
    }
}