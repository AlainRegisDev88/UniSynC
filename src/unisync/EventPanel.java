package unisync;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class EventPanel extends JPanel {

    // Part 1: the fields

    private AppData data;

    // common form inputs
    private JComboBox<String> typeBox;
    private JTextField idField;
    private JTextField nameField;
    private JTextField dateField;
    private JTextField capacityField;
    private JTextField budgetField;
    private JComboBox<String> clubBox;
    private JComboBox<String> venueBox;

    // Workshop inputs
    private JTextField facilitatorField;
    private JTextField feeField;
    private JTextField materialsField;

    // Fundraiser inputs
    private JTextField targetField;
    private JTextField raisedField;
    private JTextField setupField;
    private JTextField publicityField;

    // Competition inputs
    private JTextField prizeField;
    private JTextField judgesField;
    private JTextField judgeFeeField;

    // swapping the type-specific fields
    private CardLayout typeCards;
    private JPanel typePanel;

    // the table
    private DefaultTableModel tableModel;

    // the bottom row
    private JComboBox<String> eventBox;
    private JComboBox<String> memberBox;

    // Part 2: the layout

    public EventPanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 2a. NORTH: the form
        JPanel form = new JPanel(new BorderLayout(8, 8));

        JPanel common = new JPanel(new GridLayout(0, 4, 8, 8));
        typeBox = new JComboBox<>(new String[] {"Workshop", "Fundraiser", "Competition"});
        idField = new JTextField();
        nameField = new JTextField();
        dateField = new JTextField();
        capacityField = new JTextField();
        budgetField = new JTextField();
        clubBox = new JComboBox<>();
        venueBox = new JComboBox<>();

        common.add(new JLabel("Type:"));
        common.add(typeBox);
        common.add(new JLabel("Event ID:"));
        common.add(idField);
        common.add(new JLabel("Name:"));
        common.add(nameField);
        common.add(new JLabel("Date (YYYY-MM-DD):"));
        common.add(dateField);
        common.add(new JLabel("Capacity:"));
        common.add(capacityField);
        common.add(new JLabel("Budget (GHS):"));
        common.add(budgetField);
        common.add(new JLabel("Club:"));
        common.add(clubBox);
        common.add(new JLabel("Venue:"));
        common.add(venueBox);
        form.add(common, BorderLayout.NORTH);

        typeCards = new CardLayout();
        typePanel = new JPanel(typeCards);

        JPanel workshopFields = new JPanel(new GridLayout(0, 4, 8, 8));
        facilitatorField = new JTextField();
        feeField = new JTextField();
        materialsField = new JTextField();
        workshopFields.add(new JLabel("Facilitator:"));
        workshopFields.add(facilitatorField);
        workshopFields.add(new JLabel("Facilitator fee:"));
        workshopFields.add(feeField);
        workshopFields.add(new JLabel("Material cost per person:"));
        workshopFields.add(materialsField);

        JPanel fundraiserFields = new JPanel(new GridLayout(0, 4, 8, 8));
        targetField = new JTextField();
        raisedField = new JTextField();
        setupField = new JTextField();
        publicityField = new JTextField();
        fundraiserFields.add(new JLabel("Target amount:"));
        fundraiserFields.add(targetField);
        fundraiserFields.add(new JLabel("Amount raised so far:"));
        fundraiserFields.add(raisedField);
        fundraiserFields.add(new JLabel("Setup cost:"));
        fundraiserFields.add(setupField);
        fundraiserFields.add(new JLabel("Publicity cost:"));
        fundraiserFields.add(publicityField);

        JPanel competitionFields = new JPanel(new GridLayout(0, 4, 8, 8));
        prizeField = new JTextField();
        judgesField = new JTextField();
        judgeFeeField = new JTextField();
        competitionFields.add(new JLabel("Prize amount:"));
        competitionFields.add(prizeField);
        competitionFields.add(new JLabel("Number of judges:"));
        competitionFields.add(judgesField);
        competitionFields.add(new JLabel("Fee per judge:"));
        competitionFields.add(judgeFeeField);

        // the names must match the typeBox text exactly
        typePanel.add(workshopFields, "Workshop");
        typePanel.add(fundraiserFields, "Fundraiser");
        typePanel.add(competitionFields, "Competition");
        form.add(typePanel, BorderLayout.CENTER);

        JPanel createRow = new JPanel(new FlowLayout());
        JButton createButton = new JButton("Create event");
        createRow.add(createButton);
        form.add(createRow, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);

        // 2b. CENTER: the table
        String[] columns = {"ID", "Name", "Type", "Date", "Venue", "Club", "Registered"};
        tableModel = new DefaultTableModel(columns, 0);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        // 2c. SOUTH: register and cost
        JPanel bottom = new JPanel(new FlowLayout());
        eventBox = new JComboBox<>();
        memberBox = new JComboBox<>();
        JButton registerButton = new JButton("Register member");
        JButton costButton = new JButton("Show cost");
        bottom.add(new JLabel("Event:"));
        bottom.add(eventBox);
        bottom.add(new JLabel("Member:"));
        bottom.add(memberBox);
        bottom.add(registerButton);
        bottom.add(costButton);
        add(bottom, BorderLayout.SOUTH);

        // Part 4: the listeners
        typeBox.addActionListener(e -> typeCards.show(typePanel, (String) typeBox.getSelectedItem()));
        eventBox.addActionListener(e -> loadMembers());
        createButton.addActionListener(e -> {System.out.println("Create event button clicked!");
        createEvent();});
        registerButton.addActionListener(e -> registerMember());
        costButton.addActionListener(e -> showCost());


        // 2d. fill the dropdowns and the table
        reload();
    }
    

    // Part 3: filling the dropdowns and the table

    // Public so Mainframe can call it every time the Events page is shown.
    public void reload() {
        clubBox.removeAllItems();
        for (Club c : data.getClubs()) {
            clubBox.addItem(c.getClubId() + " - " + c.getName());
        }

        venueBox.removeAllItems();
        for (Venue v : data.getVenues()) {
            venueBox.addItem(v.getVenueId() + " - " + v.getName());
        }

        refreshEvents();
    }

    private void refreshEvents() {
        tableModel.setRowCount(0);
        for (Event ev : data.getEvents()) {
            tableModel.addRow(new Object[] {
                ev.getEventId(),
                ev.getName(),
                ev.getClass().getSimpleName(),
                ev.getDate(),
                ev.getVenue().getName(),
                ev.getOrganizingClub().getName(),
                ev.getRegisteredCount() + " of " + ev.getCapacity()
            });
        }

        eventBox.removeAllItems();
        for (Event ev : data.getEvents()) {
            eventBox.addItem(ev.getEventId() + " - " + ev.getName());
        }

        loadMembers();
    }

    // Only the members of the selected event's organizing club, the same rule as EventMenu.
    private void loadMembers() {
        memberBox.removeAllItems();
        int i = eventBox.getSelectedIndex();
        if (i == -1) {
            return;
        }
        for (Member m : data.getEvents().get(i).getOrganizingClub().getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    // Part 5: createEvent()

    private void createEvent() {
        // Stage 0: checks before reading anything
        if (clubBox.getSelectedIndex() == -1 || venueBox.getSelectedIndex() == -1) {
            showError("Create at least one club and one venue first.");
            return;
        }

        String id = idField.getText().trim();
        for (Event ev : data.getEvents()) {
            if (ev.getEventId().equals(id)) {
                showError("An event with that ID already exists.");
                return;
            }
        }

        Club club = data.getClubs().get(clubBox.getSelectedIndex());
        Venue venue = data.getVenues().get(venueBox.getSelectedIndex());

        // Stage 1: parse the input and build the objects
        LocalDate date;
        Event event;
        try {
            date = LocalDate.parse(dateField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            double amount = Double.parseDouble(budgetField.getText().trim());
            Budget budget = new Budget(amount);
            String name = nameField.getText().trim();
            String type = (String) typeBox.getSelectedItem();

            if (type.equals("Workshop")) {
                String facilitator = facilitatorField.getText().trim();
                double fee = Double.parseDouble(feeField.getText().trim());
                double materials = Double.parseDouble(materialsField.getText().trim());
                event = new Workshop(id, name, date, capacity, club, venue, budget,
                        facilitator, fee, materials);
            } else if (type.equals("Fundraiser")) {
                double target = Double.parseDouble(targetField.getText().trim());
                double raised = Double.parseDouble(raisedField.getText().trim());
                double setup = Double.parseDouble(setupField.getText().trim());
                double publicity = Double.parseDouble(publicityField.getText().trim());
                event = new Fundraiser(id, name, date, capacity, club, venue, budget,
                        target, raised, setup, publicity);
            } else {
                double prize = Double.parseDouble(prizeField.getText().trim());
                int judges = Integer.parseInt(judgesField.getText().trim());
                double feePerJudge = Double.parseDouble(judgeFeeField.getText().trim());
                event = new Competition(id, name, date, capacity, club, venue, budget,
                        prize, judges, feePerJudge);
            }
        } catch (DateTimeParseException ex) {
            showError("Date must be in YYYY-MM-DD format.");
            return;
        } catch (NumberFormatException ex) {
            // Must come before IllegalArgumentException, because it is a subclass of it.
            showError("Capacity, budget and amounts must be numbers.");
            return;
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }

        // Stage 2: book the venue. The event is only added if the booking succeeds.
        try {
            venue.bookVenue(date, event);
            data.getEvents().add(event);
            club.addEvent(event);
            JOptionPane.showMessageDialog(this,
                    "Event created and " + venue.getName() + " booked for " + date + ".",
                    "Created", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            refreshEvents();
        } catch (VenueBookingException ex) {
            showError("Booking failed: " + ex.getMessage());
        }
    }

    // Part 6: registerMember() and showCost()

    private void registerMember() {
        int eventIndex = eventBox.getSelectedIndex();
        int memberIndex = memberBox.getSelectedIndex();
        if (eventIndex == -1) {
            showError("Pick an event and a member first.");
            return;
        }
        if (memberIndex == -1) {
            showError("This club has no members.");
            return;
        }

        Event event = data.getEvents().get(eventIndex);
        Member member = event.getOrganizingClub().getMembers().get(memberIndex);

        // A full event is not an exception: registerMember returns false (doc Section 3.1).
        if (member.registerForEvent(event)) {
            JOptionPane.showMessageDialog(this,
                    member.getName() + " registered. " + event.getRegisteredCount()
                            + " of " + event.getCapacity() + " places taken.",
                    "Registered", JOptionPane.INFORMATION_MESSAGE);
            refreshEvents();
            eventBox.setSelectedIndex(eventIndex);
        } else {
            showError("Refused: the event is full or the member is already registered.");
        }
    }

    private void showCost() {
        int i = eventBox.getSelectedIndex();
        if (i == -1) {
            showError("Pick an event first.");
            return;
        }

        // Declared as Event: Java runs the calculateCost() of the real type (polymorphism).
        Event event = data.getEvents().get(i);
        JOptionPane.showMessageDialog(this,
                event.getName() + " (" + event.getClass().getSimpleName() + ") costs GHS "
                        + String.format("%.2f", event.calculateCost()),
                "Event cost", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearFields() {
        JTextField[] fields = {idField, nameField, dateField, capacityField, budgetField,
            facilitatorField, feeField, materialsField,
            targetField, raisedField, setupField, publicityField,
            prizeField, judgesField, judgeFeeField};
        for (JTextField f : fields) {
            f.setText("");
        }
    }

}
