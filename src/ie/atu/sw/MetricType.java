package ie.atu.sw;

/**
 * An enum that represents the three available similarity metrics.
 * Each constant knows its display name, how to create the right metric object,
 * and whether a higher or lower score means more similar.
 */
public enum MetricType {

    COSINE("Cosine Similarity"),
    DOT_PRODUCT("Dot Product"),
    EUCLIDEAN("Euclidean Distance");

    private final String name;

    MetricType(String name) {
        this.name = name;
    }

    /**
     * Returns the name shown in the settings panel and menu.
     * Running time: O(1) - just returns a stored string, no work done.
     *
     * @return the display name of this metric
     */
    public String displayName() {
        return name;
    }

    /**
     * Creates and returns the right SimilarityMetric object for this type.
     * Running time: O(1) - just creates one small object, no loops.
     *
     * @return a new instance of the matching metric class
     */
    public SimilarityMetric create() {
        return switch (this) {
            case COSINE -> new CosineSimilarity();
            case DOT_PRODUCT -> new DotProduct();
            case EUCLIDEAN -> new EuclideanDistance();
        };
    }

    /**
     * Returns true if a higher score means more similar for this metric.
     * Cosine and dot product work this way - higher is better.
     * Euclidean is the opposite - lower means closer, so returns false.
     *
     * SimilaritySearch uses this to decide which way to sort the results.
     *
     * Running time: O(1) - one simple check, no loops.
     *
     * @return true for cosine and dot product, false for Euclidean
     */
    public boolean higherIsBetter() {
        return this != EUCLIDEAN;
    }
}
