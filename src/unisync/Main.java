package unisync;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    // Prints a heading at the start of a step.
    private static void printStepStart(int number, String title) {
        System.out.println();
        System.out.println(">>> STEP " + number + ": " + title);
        System.out.println("----------------------------------------------");
    }

    // Prints a line at the end of a step.
    private static void printStepEnd(int number) {
        System.out.println("<<< Step " + number + " done.");
    }

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println("   UniSynC - University Sync Club (CLI Demo)");
        System.out.println("   Ashesi University");
        System.out.println("==============================================");

        // Run the demo journey
        DemoJourney.run();

        Scanner scanner = new Scanner(System.in);
        AppData data = new AppData();

        

    }
}
