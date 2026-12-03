package unisync;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel{

    private AppData data;
    private JLabel clubsLabel;
    private JLabel venuesLabel;
    private JLabel membersLabel;
    private JLabel eventsLabel;

    DashboardPanel(AppData data) {
        this.data = data;
        setLayout(new  GridLayout(2, 2, 10, 10));
        clubsLabel = new JLabel("Total Clubs: " + data.getClubs().size(), SwingConstants.CENTER);
        clubsLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        venuesLabel = new JLabel("Total Venues: " + data.getVenues().size(), SwingConstants.CENTER);
        venuesLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        membersLabel = new JLabel("Total Members: " + data.getMembers().size(), SwingConstants.CENTER);
        membersLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        eventsLabel = new JLabel("Total Events: " + data.getEvents().size(), SwingConstants.CENTER);
        eventsLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        add(clubsLabel);
        add(venuesLabel);
        add(membersLabel);
        add(eventsLabel);
    }

    public void refresh() {
        clubsLabel.setText("Total Clubs: " + data.getClubs().size());
        venuesLabel.setText("Total Venues: " + data.getVenues().size());
        membersLabel.setText("Total Members: " + data.getMembers().size());
        eventsLabel.setText("Total Events: " + data.getEvents().size());
    }

}
