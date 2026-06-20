package ie.atu.sw;

/**
 * This is where the application starts.
 * It just creates a Menu and calls start() on it.
 * All the real work happens inside Menu.
 */
public class Runner {

    /**
     * Main method - the entry point of the application.
     * Running time: O(1) - just creates one object and calls one method on it.
     *
     * @param args not used
     * @throws Exception if something goes wrong in the menu
     */
    public static void main(String[] args) throws Exception {
        new Menu().start();
    }
}
