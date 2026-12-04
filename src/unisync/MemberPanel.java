package unisync;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MemberPanel extends JPanel {

    // Part 1: the fields

    private AppData data;

    // the create form
    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField roleField;

    // the table
    private DefaultTableModel tableModel;

    // the Add row
    private JComboBox<String> addClubBox;
    private JComboBox<String> addMemberBox;

    // the Remove row
    private JComboBox<String> removeClubBox;
    private JComboBox<String> removeMemberBox;

    // Part 2: the layout

    public MemberPanel(AppData data) {
        this.data = data;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 2a. NORTH: the create form
        JPanel form = new JPanel(new BorderLayout());

        JPanel fields = new JPanel(new GridLayout(0, 4, 8, 8));
        idField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        roleField = new JTextField();
        roleField.setText("Member");
        fields.add(new JLabel("Member ID:"));
        fields.add(idField);
        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Email:"));
        fields.add(emailField);
        fields.add(new JLabel("Role:"));
        fields.add(roleField);
        form.add(fields, BorderLayout.CENTER);

        JPanel createRow = new JPanel(new FlowLayout());
        JButton createButton = new JButton("Create member");
        createRow.add(createButton);
        form.add(createRow, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);

        // 2b. CENTER: the table
        String[] columns = {"ID", "Name", "Email", "Role", "Clubs"};
        tableModel = new DefaultTableModel(columns, 0);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        // 2c. SOUTH: membership
        JPanel membership = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel addRow = new JPanel(new FlowLayout());
        addClubBox = new JComboBox<>();
        addMemberBox = new JComboBox<>();
        JButton addButton = new JButton("Add to club");
        addRow.add(new JLabel("Add:"));
        addRow.add(new JLabel("Club:"));
        addRow.add(addClubBox);
        addRow.add(new JLabel("Member:"));
        addRow.add(addMemberBox);
        addRow.add(addButton);

        JPanel removeRow = new JPanel(new FlowLayout());
        removeClubBox = new JComboBox<>();
        removeMemberBox = new JComboBox<>();
        JButton removeButton = new JButton("Remove from club");
        removeRow.add(new JLabel("Remove:"));
        removeRow.add(new JLabel("Club:"));
        removeRow.add(removeClubBox);
        removeRow.add(new JLabel("Member:"));
        removeRow.add(removeMemberBox);
        removeRow.add(removeButton);

        membership.add(addRow);
        membership.add(removeRow);
        add(membership, BorderLayout.SOUTH);

        // 2d. listeners, then reload()
        createButton.addActionListener(e -> createMember());
        addButton.addActionListener(e -> addToClub());
        removeButton.addActionListener(e -> removeFromClub());
        removeClubBox.addActionListener(e -> loadClubMembers());

        reload();
    }

    // Part 3: filling everything

    // Public so Mainframe can call it every time the Members page is shown.
    public void reload() {
        addClubBox.removeAllItems();
        removeClubBox.removeAllItems();
        for (Club c : data.getClubs()) {
            addClubBox.addItem(c.getClubId() + " - " + c.getName());
            removeClubBox.addItem(c.getClubId() + " - " + c.getName());
        }

        refreshMembers();
        loadClubMembers();
    }

    private void refreshMembers() {
        tableModel.setRowCount(0);
        for (Member m : data.getMembers()) {
            String clubs = "";
            for (Club c : m.getClubs()) {
                if (!clubs.isEmpty()) {
                    clubs += ", ";
                }
                clubs += c.getName();
            }
            if (clubs.isEmpty()) {
                clubs = "-";
            }
            tableModel.addRow(new Object[] {
                m.getMemberId(), m.getName(), m.getEmail(), m.getMemberRole(), clubs
            });
        }

        // Anyone can join a club, so the Add row lists every member.
        addMemberBox.removeAllItems();
        for (Member m : data.getMembers()) {
            addMemberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    // The Remove row only lists the selected club's own members.
    private void loadClubMembers() {
        removeMemberBox.removeAllItems();
        int i = removeClubBox.getSelectedIndex();
        if (i == -1) {
            return;
        }
        for (Member m : data.getClubs().get(i).getMembers()) {
            removeMemberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    // Part 4: createMember()

    private void createMember() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String role = roleField.getText().trim();

        for (Member m : data.getMembers()) {
            if (m.getMemberId().equals(id)) {
                showError("A member with that ID already exists.");
                return;
            }
        }

        // Validation lives in Member's constructor; the panel only shows its message.
        try {
            data.getMembers().add(new Member(id, name, email, role));
            JOptionPane.showMessageDialog(this, "Member created.", "Created",
                    JOptionPane.INFORMATION_MESSAGE);
            idField.setText("");
            nameField.setText("");
            emailField.setText("");
            roleField.setText("Member");
            refreshMembers();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // Part 5: addToClub() and removeFromClub()

    private void addToClub() {
        int clubIndex = addClubBox.getSelectedIndex();
        int memberIndex = addMemberBox.getSelectedIndex();
        if (clubIndex == -1 || memberIndex == -1) {
            showError("Create at least one club and one member first.");
            return;
        }

        Club club = data.getClubs().get(clubIndex);
        Member member = data.getMembers().get(memberIndex);

        // Club.addMember silently ignores duplicates, so check first.
        if (club.getMembers().contains(member)) {
            showError("Already a member.");
            return;
        }

        club.addMember(member);
        JOptionPane.showMessageDialog(this, member.getName() + " added to " + club.getName() + ".",
                "Added", JOptionPane.INFORMATION_MESSAGE);
        refreshMembers();
        loadClubMembers();
    }

    private void removeFromClub() {
        int clubIndex = removeClubBox.getSelectedIndex();
        if (clubIndex == -1) {
            showError("Pick a club first.");
            return;
        }
        int memberIndex = removeMemberBox.getSelectedIndex();
        if (memberIndex == -1) {
            showError("This club has no members.");
            return;
        }

        Club club = data.getClubs().get(clubIndex);
        Member member = club.getMembers().get(memberIndex);

        if (club.removeMember(member)) {
            JOptionPane.showMessageDialog(this, member.getName() + " removed from " + club.getName() + ".",
                    "Removed", JOptionPane.INFORMATION_MESSAGE);
            refreshMembers();
            loadClubMembers();
        } else {
            showError("That member was not in the club.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

}
