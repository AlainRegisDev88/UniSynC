package unisync;

import java.util.List;
import java.util.Scanner;

public class BudgetMenu {

    public static void run(Scanner scanner, AppData data) {
        Event event = chooseEvent(scanner, data);
        if (event == null) {
            return;
        }
        Budget budget = event.getBudget();

        int choice;
        do {
            System.out.println();
            System.out.println("BUDGET MENU - " + event.getName());
            System.out.println("1. View budget summary");
            System.out.println("2. Record an expense");
            System.out.println("0. Back");

            choice = InputHelper.readChoice(scanner, "Choose an option: ", 0, 2);
            switch (choice) {
                case 1:
                    viewSummary(budget);
                    break;
                case 2:
                    recordExpense(scanner, budget);
                    break;
                case 0:
                    System.out.println("Returning to the main menu.");
                    break;
                default:
                    System.out.println("Invalid option, try again.");
            }
        } while (choice != 0);
    }

    private static Event chooseEvent(Scanner scanner, AppData data) {
        List<Event> events = data.getEvents();
        if (events.isEmpty()) {
            System.out.println("Nothing to show yet.");
            return null;
        }
        System.out.println();
        System.out.println("Choose an event:");
        for (int i = 0; i < events.size(); i++) {
            Event e = events.get(i);
            System.out.println((i + 1) + ". " + e.getEventId() + " | " + e.getName() + " | " + e.getDate());
        }
        int choice = InputHelper.readChoice(scanner, "Event number: ", 1, events.size());
        return events.get(choice - 1);
    }

    private static void viewSummary(Budget budget) {
        System.out.println();
        System.out.println("Budget summary");
        System.out.println("Allocated amount: GHS " + budget.getAllocatedAmount());
        System.out.println("Expenses:");
        if (budget.getExpenses().isEmpty()) {
            System.out.println("  No expenses recorded yet.");
        } else {
            for (String description : budget.getExpenses().keySet()) {
                System.out.println("  " + description + ": GHS " + budget.getExpenses().get(description));
            }
        }
        System.out.println("Total expenses: GHS " + budget.getTotalExpenses());
        System.out.println("Remaining funds: GHS " + budget.getRemainingFunds());
        if (budget.isOverBudget()) {
            System.out.println("Over budget: Yes");
        } else {
            System.out.println("Over budget: No");
        }
    }

    private static void recordExpense(Scanner scanner, Budget budget) {
        String description = InputHelper.readString(scanner, "Expense description: ");
        double amount = InputHelper.readDouble(scanner, "Expense amount (GHS): ");
        try {
            budget.recordExpense(description, amount);
            System.out.println("Expense recorded.");
            System.out.println("Remaining funds: GHS " + budget.getRemainingFunds());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
