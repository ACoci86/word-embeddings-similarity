package ie.atu.sw;

/**
 * Calculates cosine similarity between two word vectors.
 * It measures the angle between the vectors, not their length,
 * so two vectors pointing in the same direction score close to 1.0
 * even if they have different magnitudes.
 *
 * This is the default metric.
 * A score of 1.0 means identical direction, 0.0 means completely unrelated.
 */
public class CosineSimilarity implements SimilarityMetric {

    /**
     * Computes cosine similarity between vectors a and b.
     * We only need one pass to get the dot product and both magnitudes together.
     *
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, doing three small sums in the same pass.
     *
     * @param a first vector
     * @param b second vector
     * @return cosine similarity score between 0.0 and 1.0
     */
    @Override
    public double compute(double[] a, double[] b) {
        double dot = 0.0, magA = 0.0, magB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            magA += a[i] * a[i];
            magB += b[i] * b[i];
        }
        if (magA == 0.0 || magB == 0.0)
            return 0.0;
        return dot / (Math.sqrt(magA) * Math.sqrt(magB));
    }
}
