package unisync;

import javax.swing.*;

import java.awt.*;
import java.util.Map;

public class BudgetPanel extends JPanel {

    private AppData data;
    private JLabel budgetLabel;
    private JComboBox<String> eventBox;

    private JLabel allocatedLabel;
    private JLabel totalLabel;
    private JLabel remainingLabel;
    private JLabel overLabel;

    private JTextField descField;
    private JTextField amountField;

    private JButton recordButton;

    private JTextArea expensesArea;

    public BudgetPanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel();
        eventBox = new JComboBox<>();

        top.add(new JLabel("Event: "));
        top.add(eventBox);
        add(top, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(5, 5));

        JPanel labels = new JPanel(new GridLayout(4, 1, 5, 5));
        allocatedLabel = new JLabel("");
        totalLabel = new JLabel("");
        remainingLabel = new JLabel("");
        overLabel = new JLabel("");
        labels.add(allocatedLabel);
        labels.add(totalLabel);
        labels.add(remainingLabel);
        labels.add(overLabel);
        middle.add(labels, BorderLayout.NORTH);

        expensesArea = new JTextArea(5, 25);
        expensesArea.setEditable(false);
        middle.add(new JScrollPane(expensesArea), BorderLayout.CENTER);

        add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        descField = new JTextField(12);
        amountField = new JTextField(8);
        recordButton = new JButton("Record expense");
        bottom.add(new JLabel("Description: "));
        bottom.add(descField);
        bottom.add(new JLabel("Amount: "));
        bottom.add(amountField);
        bottom.add(recordButton);
        add(bottom, BorderLayout.SOUTH);

        eventBox.addActionListener(e -> showSummary());

        recordButton.addActionListener(e -> recordExpense());
    }

    public void loadEvents() {
        eventBox.removeAllItems();
        for (Event e : data.getEvents()) {
            eventBox.addItem(e.getEventId() + " - " + e.getName());
        }
        showSummary();
    }

    private void showSummary() {
        int i = eventBox.getSelectedIndex();
        if( i == -1) {
            allocatedLabel.setText("No events yet. Create one in Events first.");
            totalLabel.setText("");
            remainingLabel.setText("");
            overLabel.setText("");
            expensesArea.setText("");
            return;
        }

        Budget b = data.getEvents().get(i).getBudget();
        if (b == null) {
            allocatedLabel.setText("This event has no budget");
            totalLabel.setText("");
            remainingLabel.setText("");
            overLabel.setText("");
            expensesArea.setText("");
            return;
        }

        allocatedLabel.setText("Allocated: GHS " + String.format("%.2f", b.getAllocatedAmount()));
        totalLabel.setText("Total expenses: GHS " + String.format("%.2f", b.getTotalExpenses()));
        remainingLabel.setText("Remaining: GHS " + String.format("%.2f", b.getRemainingFunds()));
        overLabel.setText("Over budget: " + (b.isOverBudget() ? "Yes" : "No"));

        expensesArea.setText("");
        if (b.getExpenses().isEmpty()) {
            expensesArea.setText("No expenses yet.");
        } else {
            for (Map.Entry<String, Double> en : b.getExpenses().entrySet()) {
                expensesArea.append(en.getKey() + ": GHS " + String.format("%.2f", en.getValue()) + "\n");
            }
        }
    }

    private void recordExpense() {
        int i = eventBox.getSelectedIndex();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Pick an event first", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String desc = descField.getText().trim();

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Budget b = data.getEvents().get(i).getBudget();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "This event has no budget", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            b.recordExpense(desc, amount);
            showSummary();
            descField.setText("");
            amountField.setText("");
            JOptionPane.showMessageDialog(this, "Expense recorded.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}
