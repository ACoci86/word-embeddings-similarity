package ie.atu.sw;

/**
 * Calculates Euclidean distance between two word vectors.
 * This measures the straight-line distance between two points in vector space.
 *
 * Important: unlike cosine and dot product, a LOWER score means MORE similar
 * because the words are closer together in vector space.
 * SimilaritySearch handles this correctly by sorting ascending when
 * this metric is selected.
 */
public class EuclideanDistance implements SimilarityMetric {

    /**
     * Computes the Euclidean distance between vectors a and b.
     * One pass to get the squared differences, then one square root at the end.
     *
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, and the square root at the end is
     * constant time.
     *
     * @param a first vector
     * @param b second vector
     * @return the distance - lower means the words are more similar
     */
    @Override
    public double compute(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}
