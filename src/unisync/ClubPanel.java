package unisync;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClubPanel extends JPanel {
    private AppData data;
    private JTextField clubIdField;
    private JTextField nameField;
    private JTextField descriptionField;

    private DefaultTableModel tableModel;

    public ClubPanel(AppData data) {
        this.data = data;

        setLayout(new BorderLayout());

        //Heading
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        clubIdField = new JTextField();
        nameField = new JTextField();
        descriptionField = new JTextField();

        formPanel.add(new JLabel("Club ID:"));
        formPanel.add(clubIdField);

        formPanel.add(new JLabel("Club Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Description:"));
        formPanel.add(descriptionField);

        JButton addButton = new JButton("Add Club");
        JButton refreshButton = new JButton("Refresh");

        formPanel.add(addButton);
        formPanel.add(refreshButton);

        add(formPanel, BorderLayout.NORTH);

        // Table for displaying clubs
        String[] columns = {"Club ID", "Club Name", "Description"};

        tableModel = new DefaultTableModel(columns, 0);

        JTable clubTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(clubTable);

        add(scrollPane, BorderLayout.CENTER);


        // Button actions
        addButton.addActionListener(e -> addClub());

        refreshButton.addActionListener(e -> refreshTable());

        // Display existing clubs
        refreshTable();

    }

    private void addClub() {
        String clubId = clubIdField.getText().trim();
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();

        try {
            // check whether the club ID already exists
            for (Club club : data.getClubs()) {
                if (club.getClubId().equalsIgnoreCase(clubId)) {
                    JOptionPane.showMessageDialog(this, "A club with this ID already exists.");
                    return;
                }
            }
            

            // Create club
            Club club = new Club(clubId, name, description);

            // Add club to data
            data.getClubs().add(club);

            JOptionPane.showMessageDialog(this, "Club added successfully.");

            // Clear input fields
            clubIdField.setText("");
            nameField.setText("");
            descriptionField.setText("");

            // Update table
            refreshTable();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());


        }
    
    }

    private void refreshTable() {
        // Clear existing rows
        tableModel.setRowCount(0); 

        for (Club club : data.getClubs()) {
            Object[] row = {club.getClubId(), club.getName(), club.getDescription()};
            tableModel.addRow(row);

        }
    }
}
