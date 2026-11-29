package unisync;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InputHelper {
    public static int readInt(Scanner scanner, String prompt){
        int value;
        while (true) {
            System.out.print(prompt); 
            String input = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                break; // exit loop if parsing is successful
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
        return value;
    }

    public static double readDouble(Scanner scanner, String prompt){
        double value;
        while (true) {
            System.out.print(prompt); 
            String input = scanner.nextLine().trim();
            try {
                value = Double.parseDouble(input);
                break; // exit loop if parsing is successful
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
        return value;
    }

    public static String readString(Scanner scanner, String prompt){
        String value;
        while (true) {
            System.out.print(prompt); 
            value = scanner.nextLine().trim();
            if (!value.isBlank()) {
                break; // exit loop if input is not blank
            } else {
                System.out.println("Invalid input. Please enter a non-blank string.");
            }
        }
        return value;
    }

    public static LocalDate readDate(Scanner scanner, String prompt){
        LocalDate date;
        while (true) {
            System.out.print(prompt); 
            String input = scanner.nextLine().trim();
            try {
                date = LocalDate.parse(input);
                break; // exit loop if parsing is successful
            } catch (DateTimeParseException e) {
                System.out.println("Invalid input. Please enter a valid date in the format YYYY-MM-DD.");
            }
        }
        return date;
    }


}
