package ie.atu.sw;

import module java.base;

/**
 * Sorts result strings by their score in descending order (highest first).
 *
 * Used for cosine and dot product where higher score = more similar.
 * For Euclidean distance, SimilaritySearch calls .reversed() on this
 * comparator so the lowest distance appears first.
 */
public class ScoreComparator implements Comparator<String> {

    /**
     * Compares two result strings by their score value.
     * Splits each string on "=>" to extract the number on the right side.
     *
     * Running time: O(1) - just splits and parses two short fixed-format
     * strings, no loops.
     *
     * @param a first result string
     * @param b second result string
     * @return negative if a scores higher, positive if b scores higher
     */
    @Override
    public int compare(String a, String b) {
        double sa = Double.parseDouble(a.split("=>")[1].trim());
        double sb = Double.parseDouble(b.split("=>")[1].trim());
        return Double.compare(sb, sa); // descending
    }
}
