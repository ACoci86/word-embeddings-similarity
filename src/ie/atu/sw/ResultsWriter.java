package ie.atu.sw;

import module java.base;

/**
 * Writes the top results to a text file.
 * The file includes the original expression that was entered, a timestamp
 * so you know when it was generated, and the numbered list of results.
 */
public class ResultsWriter {

    /**
     * Writes a list of result strings to the given file path.
     * Also writes the original expression and a timestamp at the top.
     * Overwrites any existing file at that path.
     *
     * Running time: O(n) where n = number of results.
     * One loop that writes one line per result, plus a small fixed header.
     *
     * @param results    the list of result strings to write
     * @param filePath   where to save the file
     * @param expression the original expression the user typed
     * @throws IOException if the file cannot be written
     */
    public void write(List<String> results, String filePath, String expression) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")); // ISO 8601 format
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("Word analogy results"); writer.newLine();
            writer.write("===================="); writer.newLine();
            writer.write("Expression : " + expression); writer.newLine();
            writer.write("Generated  : " + timestamp);  writer.newLine();
            writer.write("===================="); writer.newLine();
            for (int i = 0; i < results.size(); i++) {
                writer.write((i + 1) + ") " + results.get(i));
                writer.newLine();
            }
        }
    }
}