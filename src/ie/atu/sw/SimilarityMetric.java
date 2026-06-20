package ie.atu.sw;

/**
 * This interface defines what every similarity metric must be able to do.
 * Any class that implements it just needs to provide a compute() method
 * that takes two vectors and returns a score.
 *
 * Having an interface here means SimilaritySearch doesn't need to know
 * which specific metric is being used - it just calls compute() and
 * trusts the implementation to do the right thing.
 */
public interface SimilarityMetric {

    /**
     * Computes a score between two vectors.
     * For cosine and dot product, higher means more similar.
     * For Euclidean distance, lower means more similar.
     *
     * Running time: O(d) where d = number of dimensions (50).
     * Every implementation walks both vectors once, doing a small fixed
     * amount of work at each index.
     *
     * @param a the first vector
     * @param b the second vector
     * @return a score representing how similar or distant the two vectors are
     */
    double compute(double[] a, double[] b);
}
