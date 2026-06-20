package ie.atu.sw;

import module java.base;

/**
 * Parses a word analogy expression and works out the result vector.
 * For example "irish - whiskey + vodka" means: take the vector for "irish",
 * subtract "whiskey"'s vector, then add "vodka"'s vector.
 *
 * The expression has already been validated by Menu before this class
 * is called, so we can focus only on the computation here.
 */
public class WordAnalogy {

    private final Map<String, double[]> embeddings;

    /**
     * Constructor - stores a reference to the embeddings map.
     * Running time: O(1) - just stores a reference, no work done.
     *
     * @param embeddings the loaded word embeddings map
     */
    public WordAnalogy(Map<String, double[]> embeddings) {
        this.embeddings = embeddings;
    }

    /**
     * Works out the result vector for a given analogy expression.
     * Splits the expression into tokens and walks through them two at a time
     * (operator then word), applying each operation to build up the result.
     *
     * Running time: O(k * d) where k = number of words in the expression
     * and d = dimensions. For each of the k words we do d operations.
     * In practice k is tiny - usually just 3 words.
     *
     * @param expression the analogy expression, e.g. "irish - whiskey + vodka"
     * @return the resulting vector after all operations are applied
     * @throws IllegalArgumentException if any word is not in the embeddings map
     */
    public double[] compute(String expression) {
        String[] tokens = expression.trim().toLowerCase().split("\\s+");

        // Start with the first word's vector. Clone it as a safety measure so that
        // even if any future operation were to modify its input array, the original
        // vector stored in the map stays untouched
        double[] result = getVector(tokens[0]).clone();

        // Walk through the remaining tokens in pairs: [operator, word]
        int i = 1;
        while (i < tokens.length - 1) {
            double[] vec = getVector(tokens[i + 1]);
            result = switch (tokens[i]) {
                case "+" -> VectorMaths.add(result, vec);
                case "-" -> VectorMaths.subtract(result, vec);
                case "*" -> VectorMaths.multiply(result, vec);
                case "/" -> VectorMaths.divide(result, vec);
                default -> throw new IllegalArgumentException("Unknown operator: " + tokens[i]);
            };
            i += 2;
        }
        return result;
    }

    /**
     * Looks up a word in the embeddings map and returns its vector.
     * Running time: O(1) on average - HashMap lookup jumps straight to
     * the right bucket, no loop needed.
     *
     * @param word the word to look up
     * @return the vector for that word
     * @throws IllegalArgumentException if the word is not in the map
     */
    private double[] getVector(String word) {
        double[] vec = embeddings.get(word);
        if (vec == null)
            throw new IllegalArgumentException("Word not found in embeddings: '" + word + "'");
        return vec;
    }
}