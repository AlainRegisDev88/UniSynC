package unisync;

// import java.time.LocalDate;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    // // Prints a heading at the start of a step.
    // private static void printStepStart(int number, String title) {
    // System.out.println();
    // System.out.println(">>> STEP " + number + ": " + title);
    // System.out.println("----------------------------------------------");
    // }

    // // Prints a line at the end of a step.
    // private static void printStepEnd(int number) {
    // System.out.println("<<< Step " + number + " done.");
    // }

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println("   UniSynC - University Sync Club (CLI Demo)");
        System.out.println("   Ashesi University");
        System.out.println("==============================================");


        Scanner scanner = new Scanner(System.in);
        AppData data = new AppData();

        // Load the saved data. If loading fails, keep the empty AppData so the app still runs.
        // Saving would then overwrite the file with that empty data, so remember the failure.
        boolean loadFailed = false;
        try {
            Database.createTables();
            data = DataStore.loadAll();
            System.out.println("Loaded " + data.getClubs().size() + " clubs, "
                    + data.getMembers().size() + " members.");
        } catch (SQLException e) {
            System.out.println("Error: could not load saved data: " + e.getMessage());
            loadFailed = true;
        } catch (IllegalArgumentException e) {
            // A saved row broke a model rule, for example the file was edited by hand.
            System.out.println("Error: could not load saved data: " + e.getMessage());
            loadFailed = true;
        }

        int choice;

        do {
            System.out.println();
            System.out.println("Main Menu:");
            System.out.println("1. Manage Clubs");
            System.out.println("2. Manage Venues");
            System.out.println("3. Manage Events");
            System.out.println("4. Manage Budgets");
            System.out.println("5. Run Demo Journey");
            System.out.println("0. Exit");

            choice = InputHelper.readChoice(scanner, "Choose an option: ", 0, 5);
            try {
                switch (choice) {
                    case 1:
                        ClubMenu.run(scanner, data);
                        break;
                    case 2:
                        VenueMenu.run(scanner, data);
                        break;
                    case 3:
                        EventMenu.run(scanner, data);
                        break;
                    case 4:
                        BudgetMenu.run(scanner, data);
                        break;
                    case 5: 
                        DemoJourney.run();
                        break;
                    case 0:
                        if (loadFailed) {
                            // Protects the saved file: this run started without its data.
                            System.out.println("Error: not saving, because the saved data could not be loaded.");
                        } else {
                            try {
                                DataStore.saveAll(data);
                                System.out.println("Data saved.");
                            } catch (SQLException e) {
                                System.out.println("Error: could not save: " + e.getMessage());
                            }
                        }
                        System.out.println("Exiting the application. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }

            catch (RuntimeException e) {
                System.out.println("Unexpected Error: " + e.getMessage());
            }

        } while (choice != 0);

    }
}
