package ie.atu.sw;

/**
 * Calculates the dot product between two word vectors.
 * Multiplies each pair of matching elements and adds them all up.
 * A higher result means the vectors are more similar.
 */
public class DotProduct implements SimilarityMetric {

    /**
     * Computes the dot product of vectors a and b.
     * One pass - multiply each pair of elements and sum them up.
     *
     * Running time: O(d) where d = number of dimensions (50).
     * Just one loop that walks both vectors once.
     *
     * @param a first vector
     * @param b second vector
     * @return the dot product - higher means more similar
     */
    @Override
    public double compute(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++)
            sum += a[i] * b[i];
        return sum;
    }
}
