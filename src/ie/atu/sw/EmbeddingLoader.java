package ie.atu.sw;

import module java.base;
import java.util.concurrent.StructuredTaskScope;

/**
 * Reads the word embeddings file and loads everything into a HashMap.
 * Each line in the file has a word followed by 50 comma-separated numbers.
 *
 * Uses virtual threads so all lines can be parsed at the same time
 * rather than one by one, which speeds things up a lot on a large file.
 * Uses StructuredTaskScope (Java 25) with scope.fork() and scope.join()
 *
 * This class also checks the file exists before trying to read it.
 * If not, it throws a clear error message back to Menu.
 */
public class EmbeddingLoader {

    /**
     * Loads the embeddings file at the given path.
     * First checks the file exists, then reads every line concurrently
     * using virtual threads and stores each word and its vector in a map.
     *
     * Running time: O(n * d) where n = number of words and d = dimensions.
     * For each of the n lines we split it on commas and read the d numbers on it,
     * so the total work is n times d. Virtual threads let us parse many lines
     * at the same time, which makes the program finish much faster in real time,
     * but the O(n * d) stays the same because the work still has to be done.
     *
     * @param filePath the path to the embeddings text file
     * @return a map from each word to its 50-dimension vector
     * @throws IllegalArgumentException if the file does not exist or is not a file
     * @throws Exception                if the file cannot be read
     */
    public Map<String, double[]> load(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists())
            throw new IllegalArgumentException("File not found: " + filePath);
        if (!file.isFile())
            throw new IllegalArgumentException("That path is not a file: " + filePath);

        // Using ConcurrentHashMap because multiple virtual threads will
        // be writing to it at the same time - a regular HashMap is not thread-safe
        Map<String, double[]> map = new ConcurrentHashMap<>();

        // StructuredTaskScope lets us run many small tasks at the same time.
        // Every scope.fork(...) starts a new virtual thread that runs in parallel.
        // scope.join() waits here until every thread has finished before moving on.
        try (var scope = StructuredTaskScope.open()) {
            List<String> lines = Files.readAllLines(Path.of(filePath));
            for (String line : lines) {
                scope.fork(() -> {
                    try {
                        String[] parts = line.split(",\\s*");
                        if (parts.length < 2)
                            return null;
                        String word = parts[0].trim();
                        double[] vector = new double[parts.length - 1];
                        for (int i = 1; i < parts.length; i++) {
                            vector[i - 1] = Double.parseDouble(parts[i].trim());
                        }
                        map.put(word, vector);
                    } catch (Exception e) {
                        // skip any line that cannot be parsed
                    }
                    return null;
                });
            }
            scope.join(); // wait here until every forked thread has finished
        } // closing the try block also closes the scope

        return map;
    }
}