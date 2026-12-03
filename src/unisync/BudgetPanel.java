package unisync;

import javax.swing.*;

import java.awt.*;
import java.time.LocalDate;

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

        JPanel middle = new JPanel();
        middle.setLayout(new GridLayout(4, 1, 5, 5));
        JLabel label1 = new JLabel("");
        JLabel label2 = new JLabel("");
        JLabel label3 = new JLabel("");
        JLabel label4 = new JLabel("");
        middle.add(label1);
        middle.add(label2);
        middle.add(label3);
        middle.add(label4);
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


        

        // eventBox.addActionListener(e -> showSummary());

        // recordButton.addActionListener(e -> recordExpense());
    }
}
