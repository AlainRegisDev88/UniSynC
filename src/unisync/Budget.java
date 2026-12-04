package unisync;

import java.util.HashMap;
import java.util.Map;

public class Budget {
    private double allocatedAmount;
    private Map<String, Double> expenses;

    public Budget(double allocatedAmount) {
        if (allocatedAmount < 0) {
            throw new IllegalArgumentException("Allocated amount cannot be negative.");
        }
        this.allocatedAmount = allocatedAmount;
        this.expenses = new HashMap<>();
    }

    public void recordExpense(String description, double amount) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Expense description cannot be blank.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than 0.");
        }
        // Recording the same description again adds to the old amount.
        if (expenses.containsKey(description)) {
            expenses.put(description, expenses.get(description) + amount);
        } else {
            expenses.put(description, amount);
        }
    }

    public double getTotalExpenses() {
        double total = 0;
        for (double amount : expenses.values()) {
            total += amount;
        }
        return total;
    }

    public double getRemainingFunds() {
        return allocatedAmount - getTotalExpenses();
    }

    public boolean isOverBudget() {
        return getRemainingFunds() < 0;
    }

    public double getAllocatedAmount() {
        return allocatedAmount;
    }

    public void setAllocatedAmount(double allocatedAmount) {
        if (allocatedAmount < 0) {
            throw new IllegalArgumentException("Allocated amount cannot be negative.");
        }
        this.allocatedAmount = allocatedAmount;
    }

    public Map<String, Double> getExpenses() {
        return expenses;
    }

    public void setExpenses(Map<String, Double> expenses) {
        if (expenses == null) {
            throw new IllegalArgumentException("Expenses map cannot be null.");
        }
        this.expenses = expenses;
    }
}
