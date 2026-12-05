package unisync;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

public class VenuePanel extends JPanel {
    
    private AppData data;

    private JTextField venueIdField;
    private JTextField nameField;
    private JTextField capacityField;
    private JTextField dateField;

    private DefaultTableModel tableModel;

    public VenuePanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 20));

        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        venueIdField = new JTextField();
        nameField = new JTextField();
        capacityField = new JTextField();
        dateField = new JTextField();

        formPanel.add(new JLabel("Venue ID:"));
        formPanel.add(venueIdField);

        formPanel.add(new JLabel("Venue Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Capacity:"));
        formPanel.add(capacityField);

        formPanel.add(new JLabel("Booking Date (YYYY-MM-DD):"));
        formPanel.add(dateField);

        JButton createButton = new JButton("Create Venue");
        JButton listButton = new JButton("List Venues");
        JButton availabilityButton = new JButton("Check Availability");
        JButton cancelButton = new JButton("Cancel Booking");
        JButton bookingsButton = new JButton("View Bookings");

        formPanel.add(createButton);
        formPanel.add(listButton);

        formPanel.add(availabilityButton);
        formPanel.add(cancelButton);
        

        add(formPanel, BorderLayout.NORTH);

        String[] columns = {"Venue ID", "Venue Name", "Capacity", "Booking Date", "Event"};

        tableModel = new DefaultTableModel(columns, 0);

        JTable venueTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(venueTable);
        add(scrollPane, BorderLayout.CENTER);

        // View bookings button
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(bookingsButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        createButton.addActionListener(e -> createVenue());
        listButton.addActionListener(e -> refreshVenues());
        availabilityButton.addActionListener(e -> checkAvailability());
        cancelButton.addActionListener(e -> cancelBooking());
        bookingsButton.addActionListener(e -> viewBookings());

        // Display existing venues
        refreshVenues();
    }


    // Create a new venue
    private void createVenue() {
        String venueId = venueIdField.getText().trim();
        String name = nameField.getText().trim();

        try {

            int capacity = Integer.parseInt(capacityField.getText().trim());

            // Check for duplicate venue ID
            for (Venue venue : data.getVenues()) {
                if (venue.getVenueId().equals(venueId)) {
                    JOptionPane.showMessageDialog(this, "A venue with this ID already exists", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Create venue
            Venue venue = new Venue(venueId, name, capacity);

            // Add venue to shared data
            data.getVenues().add(venue);

            JOptionPane.showMessageDialog(this, "Venue created successfully.");

            // Clear input fields
            venueIdField.setText("");
            nameField.setText("");
            capacityField.setText("");

            refreshVenues();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capacity must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);

            
        }

    }


    // Display all venues
    private void refreshVenues() {
        tableModel.setRowCount(0);

        for (Venue venue : data.getVenues()) {
            Object[] row = {venue.getVenueId(), venue.getName(), venue.getCapacity(), "", ""};
            tableModel.addRow(row);

        }
    }


    // Check venue availability
    private void checkAvailability() {
        Venue venue = findVenue();

        if (venue == null) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            if (venue.isAvailable(date)) {
                JOptionPane.showMessageDialog(this, venue.getName() + " is available on " + date + ".");
            } else {
                JOptionPane.showMessageDialog(this, venue.getName() + " is already booked on " + date + ".");

            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid date in YYYY-MM-DD format.", "Error", JOptionPane.ERROR_MESSAGE);

        }
    }


    // Cancel a booking
    private void cancelBooking() {
        Venue venue = findVenue();

        if (venue == null) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            venue.cancelBooking(date);
            JOptionPane.showMessageDialog(this, "Booking cancelled successfully");

            refreshVenues();

        } catch (VenueBookingException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid date in YYYY-MM-DD format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        

    }


    // View bookings for a venue
    private void viewBookings() {
        Venue venue = findVenue();

        if (venue == null) {
            return;
        }

        tableModel.setRowCount(0);

        if (venue.getBookings().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bookings yet");
            refreshVenues();

        } else {
            for (Map.Entry<LocalDate, Event> booking : venue.getBookings().entrySet()) {
                Object[] row = {venue.getVenueId(), venue.getName(), venue.getCapacity(), booking.getKey(), booking.getValue().getName()};
                tableModel.addRow(row);
            }
        }
    }


    // Find a venue using its ID
    private Venue findVenue() {
        String venueId = venueIdField.getText().trim();

        for (Venue venue : data.getVenues()) {
            if (venue.getVenueId().equals(venueId)) {
                return venue;
            }
        }

        JOptionPane.showMessageDialog(this, "Venue not found.", "Error", JOptionPane.ERROR_MESSAGE);
        return null;

    }

    public void reload() {
        refreshVenues();
    }


}
    

