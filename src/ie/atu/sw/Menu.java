package ie.atu.sw;

import module java.base;

/**
 * Handles everything the user sees and interacts with.
 * The banner, settings display, menu loop, input validation and all actions
 * live here. Runner just calls start() and this class does the rest.
 *
 * Colour scheme used:
 * - WHITE for the banner and menu borders
 * - CYAN for the settings panel and info messages
 * - GREEN for success messages
 * - RED for error messages
 * - YELLOW for results and the progress bar
 * - WHITE_BOLD for user prompts
 */
public class Menu {

    private Scanner scanner;
    private Map<String, double[]> embeddings;
    private String outputPath = "output.txt";
    private int topN = 10;
    private MetricType metricType = MetricType.COSINE;

    /**
     * Constructor - sets up the Scanner for reading user input.
     * Running time: O(1) - just creates one Scanner, no loops.
     */
    public Menu() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the application - prints the banner and then keeps showing
     * the menu until the user chooses to quit.
     *
     * Running time: depends on what the user picks. The loop itself is O(1)
     * per iteration (just a few prints and one input read), then it calls
     * the chosen action method whose running time is documented separately.
     * The whole method runs until the user quits, so there is no fixed total.
     *
     * @throws Exception if file loading or the analogy search fails
     */
    public void start() throws Exception {
        boolean running = true;
        while (running) {
            printBanner();
            printSettings();
            printMenu();
            System.out.print(ConsoleColour.WHITE_BOLD + "Select > " + ConsoleColour.RESET);
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> loadEmbeddings();
                case "2" -> runAnalogy();
                case "3" -> setOutputFile();
                case "4" -> setTopN();
                case "5" -> selectMetric();
                case "q", "Q" -> {
                    running = false;
                    quit();
                }
                default -> System.out.println(ConsoleColour.RED + "[ERROR] Invalid option." + ConsoleColour.RESET);
            }
        }
    }

    /**
     * Prints the welcome banner.
     * Running time: O(1) - fixed number of print calls.
     */
    private void printBanner() {
        System.out.print(ConsoleColour.WHITE);
        System.out.println("************************************************************");
        System.out.println("*         Word Embeddings - Similarity & Analogies         *");
        System.out.println("*                                                          *");
        System.out.println("*  Word Analogies with Vector Arithmetic & Virtual Threads *");
        System.out.println("*                                                          *");
        System.out.println("************************************************************");
        System.out.print(ConsoleColour.RESET);
    }

    /**
     * Shows the current settings above the menu so the user always knows
     * what is loaded and configured without having to guess.
     * Running time: O(1) - fixed number of print calls.
     */
    private void printSettings() {
        String loaded = (embeddings != null) ? embeddings.size() + " words" : "not loaded";
        System.out.print(ConsoleColour.CYAN);
        System.out.printf("*  Embeddings : %-43s*%n", loaded);
        System.out.printf("*  Output     : %-43s*%n", outputPath);
        System.out.printf("*  Top-N      : %-43s*%n", topN);
        System.out.printf("*  Metric     : %-43s*%n", metricType.displayName());
        System.out.println("************************************************************");
        System.out.print(ConsoleColour.RESET);
    }

    /**
     * Prints the menu options.
     * Running time: O(1) - fixed number of print calls.
     */
    private void printMenu() {
        System.out.print(ConsoleColour.WHITE);
        System.out.println("*  1) Load embeddings file                                 *");
        System.out.println("*  2) Enter operation (e.g. irish - whiskey + vodka)       *");
        System.out.println("*  3) Set output file                                      *");
        System.out.println("*  4) Set top-n results                                    *");
        System.out.println("*  5) Select similarity metric                             *");
        System.out.println("*  Q) Quit                                                 *");
        System.out.println("************************************************************");
        System.out.print(ConsoleColour.RESET);
    }

    /**
     * Asks the user for a file path and loads the embeddings.
     * File validation is handled inside EmbeddingLoader.
     * Shows a progress bar while loading so the user knows something is happening.
     *
     * Running time: O(n * d) - the heavy lifting is done inside
     * EmbeddingLoader which parses all n lines, each with d numbers.
     *
     * @throws Exception if the file cannot be read
     */
    private void loadEmbeddings() throws Exception {
        System.out.print(ConsoleColour.WHITE_BOLD + "Enter path to embeddings file: " + ConsoleColour.RESET);
        String path = scanner.nextLine().trim();
        System.out.println(ConsoleColour.CYAN + "[INFO] Loading embeddings, please wait..." + ConsoleColour.RESET);
        System.out.print(ConsoleColour.YELLOW);
        for (int i = 0; i < 100; i++) {
            printProgress(i + 1, 100);
            Thread.sleep(10);
        }
        System.out.print(ConsoleColour.RESET);
        try {
            embeddings = new EmbeddingLoader().load(path);
            System.out.println(
                    ConsoleColour.GREEN + "[OK] Loaded " + embeddings.size() + " words." + ConsoleColour.RESET);
        } catch (Exception e) {
            System.out.println(ConsoleColour.RED + "[ERROR] " + e.getMessage() + ConsoleColour.RESET);
        }
    }

    /**
     * Asks the user for a word analogy expression, validates it, runs it,
     * prints the results and saves them to the output file.
     *
     * Validation checks:
     * - Embeddings must be loaded first.
     * - Expression cannot be blank.
     * - Token count must be odd (word op word op word...).
     * - Every operator must be one of +, -, *, /
     *
     * Running time: O(n * d) - most of the time is spent in SimilaritySearch
     * comparing the result vector against all n words in the map, with d
     * operations per comparison.
     *
     * @throws Exception if the search or file write fails
     */
    private void runAnalogy() throws Exception {
        if (embeddings == null) {
            System.out.println(
                    ConsoleColour.RED + "[ERROR] Please load embeddings first (option 1)." + ConsoleColour.RESET);
            return;
        }
        System.out.print(
                ConsoleColour.WHITE_BOLD + "Enter operation (e.g. irish - whiskey + vodka): " + ConsoleColour.RESET);
        String input = scanner.nextLine().trim();

        if (!isValidExpression(input))
            return;

        try {
            double[] result = new WordAnalogy(embeddings).compute(input);

            // Extract the words (not operators) from the expression so they
            // can be excluded from the results - the input words are at even indices
            Set<String> queryWords = new HashSet<String>();
            String[] tokens = input.trim().toLowerCase().split("\\s+");
            for (int i = 0; i < tokens.length; i += 2) queryWords.add(tokens[i]);

            List<String> top = new SimilaritySearch(embeddings, metricType).findTop(result, topN, queryWords);

            System.out.print(ConsoleColour.YELLOW);
            System.out.println("\n--- Top " + topN + " Results ---");
            for (int i = 0; i < top.size(); i++) {
                System.out.println((i + 1) + ") " + top.get(i));
            }
            System.out.print(ConsoleColour.RESET);

            new ResultsWriter().write(top, outputPath, input);
            System.out.println(ConsoleColour.GREEN + "[OK] Results saved to: " + outputPath + ConsoleColour.RESET);
        } catch (IllegalArgumentException e) {
            System.out.println(ConsoleColour.RED + "[ERROR] " + e.getMessage() + ConsoleColour.RESET);
        }
    }

    /**
     * Checks that a word analogy expression is valid before we try to compute it.
     * Tokens must alternate: word, operator, word, operator, word...
     * The total token count must be odd and all operators must be +, -, *, /
     *
     * Running time: O(k) where k = number of tokens in the expression.
     * One pass through the tokens to check each operator; the Set lookup
     * is O(1) so it does not change the overall time.
     *
     * @param expression the expression typed by the user
     * @return true if valid, false if not (error message already printed)
     */
    private boolean isValidExpression(String expression) {
        if (expression.isBlank()) {
            System.out.println(ConsoleColour.RED + "[ERROR] Expression cannot be empty." + ConsoleColour.RESET);
            return false;
        }

        String[] tokens = expression.trim().toLowerCase().split("\\s+");

        if (tokens.length % 2 == 0) {
            System.out.println(ConsoleColour.RED + "[ERROR] Invalid structure. Expected: word op word op word ..."
                    + ConsoleColour.RESET);
            System.out.println(ConsoleColour.RED + "        Example: irish - whiskey + vodka" + ConsoleColour.RESET);
            return false;
        }

        Set<String> validOps = Set.of("+", "-", "*", "/");
        for (int i = 1; i < tokens.length; i += 2) {
            if (!validOps.contains(tokens[i])) {
                System.out.println(ConsoleColour.RED + "[ERROR] Unknown operator: '" + tokens[i] + "'. Use +, -, *, /"
                        + ConsoleColour.RESET);
                return false;
            }
        }
        return true;
    }

    /**
     * Lets the user change the output file path.
     * Running time: O(1) - just stores a string.
     */
    private void setOutputFile() {
        System.out.print(ConsoleColour.WHITE_BOLD + "Enter output file path: " + ConsoleColour.RESET);
        outputPath = scanner.nextLine().trim();
        System.out.println(ConsoleColour.GREEN + "[OK] Output will be saved to: " + outputPath + ConsoleColour.RESET);
    }

    /**
     * Lets the user change how many results are shown.
     * Running time: O(1) - just parses one integer.
     */
    private void setTopN() {
        System.out.print(ConsoleColour.WHITE_BOLD + "Enter number of results to show: " + ConsoleColour.RESET);
        try {
            topN = Integer.parseInt(scanner.nextLine().trim());
            System.out.println(ConsoleColour.GREEN + "[OK] Top-n set to: " + topN + ConsoleColour.RESET);
        } catch (NumberFormatException e) {
            System.out.println(
                    ConsoleColour.RED + "[ERROR] Invalid number, keeping current value: " + topN + ConsoleColour.RESET);
        }
    }

    /**
     * Lets the user switch between the three similarity metrics.
     * The hint next to each option explains which direction the scoring works.
     * Running time: O(1) - just stores an enum reference.
     */
    private void selectMetric() {
        System.out.print(ConsoleColour.WHITE);
        System.out.println("Select metric:");
        System.out.println("  1) Cosine Similarity  (higher score = more similar)");
        System.out.println("  2) Dot Product        (higher score = more similar)");
        System.out.println("  3) Euclidean Distance (lower score  = more similar)");
        System.out.print(ConsoleColour.WHITE_BOLD + "Select > " + ConsoleColour.RESET);
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> metricType = MetricType.COSINE;
            case "2" -> metricType = MetricType.DOT_PRODUCT;
            case "3" -> metricType = MetricType.EUCLIDEAN;
            default -> {
                System.out
                        .println(ConsoleColour.RED + "[ERROR] Invalid choice, metric unchanged." + ConsoleColour.RESET);
                return;
            }
        }
        System.out
                .println(ConsoleColour.GREEN + "[OK] Metric set to: " + metricType.displayName() + ConsoleColour.RESET);
    }

    /**
     * Closes the scanner and prints a goodbye message.
     * Running time: O(1) - one print and one Scanner.close(), no loops.
     */
    private void quit() {
        System.out.println(ConsoleColour.CYAN + "Goodbye!" + ConsoleColour.RESET);
        scanner.close();
    }

    /**
     * Shows a progress bar in the terminal that fills up over time.
     * Uses the carriage return character to overwrite the same line each time,
     * which creates the animation effect.
     *
     * Running time: O(1) - the bar is always 50 characters wide regardless of
     * input, so the loop runs a fixed number of times.
     * 
     * @param index the current step (starts at 1)
     * @param total the total number of steps
     */
    private void printProgress(int index, int total) {
        if (index > total)
            return;
        int size = 50;
        char done = '█';
        char todo = '░';
        int complete = (100 * index) / total;
        int completeLen = size * complete / 100;
        StringBuilder sb = new StringBuilder().append("[");
        for (int i = 0; i < size; i++)
            sb.append((i < completeLen) ? done : todo);
        System.out.print("\r" + sb + "] " + complete + "%");
        if (index == total)
            System.out.println("\n");
    }
}