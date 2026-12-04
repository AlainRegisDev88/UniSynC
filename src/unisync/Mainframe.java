package unisync;

import javax.swing.*;
import java.awt.*;

public class Mainframe extends JFrame{

    private AppData data;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardPanel dashboardPanel;
    private EventPanel eventPanel;
    private MemberPanel memberPanel;
    private BudgetPanel budgetPanel;
    private VenuePanel venuePanel;
    private ClubPanel clubPanel;


    public Mainframe(AppData data) {

        this.data = data;

        // the main window
        setTitle("UniSync - University Management System");
        setSize(1100,700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Application heading
        JLabel heading = new JLabel("Unisync");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        add(heading, BorderLayout.NORTH);

        // Navigation sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(7, 1, 5, 5));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        String [] pages = {"Dashboard", "Clubs", "Venues", "Events", "Members", "Budgets", "Exit"};

        //navigation buttons
        for (String page : pages) {
            JButton button = new JButton(page);

            button.addActionListener(e -> {
                if (page.equals("Exit")) {
                    dispose();
                } else {
                    cardLayout.show(contentPanel, page);

                    if (page.equals("Dashboard")) {
                        dashboardPanel.refresh();

                    } else if (page.equals("Events")) {
                        eventPanel.reload();

                    } else if (page.equals("Members")) {
                        memberPanel.reload();

                    } else if (page.equals("Budgets")) {
                        budgetPanel.loadEvents();
                    }
                }
            });

            sidebar.add(button);
        }
        add(sidebar, BorderLayout.WEST);


        // where different pages ll be displayed
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        for (int i = 0; i < pages.length - 1; i++) {

            if (pages[i].equals("Dashboard")) {
                dashboardPanel = new DashboardPanel(data);
                contentPanel.add(dashboardPanel, pages[i]);

            } else if (pages[i].equals("Clubs")) {
                ClubPanel clubPanel = new ClubPanel(data);
                contentPanel.add(clubPanel, pages[i]);

            } else if (pages[i].equals("Venues")) {
                VenuePanel venuePanel = new VenuePanel(data);
                contentPanel.add(venuePanel, pages[i]);

            } else if (pages[i].equals("Events")) {
                eventPanel = new EventPanel(data);
                contentPanel.add(eventPanel, pages[i]);

            } else if (pages[i].equals("Members")) {
                memberPanel = new MemberPanel(data);
                contentPanel.add(memberPanel, pages[i]);

            } else if (pages[i].equals("Budgets")) {
                budgetPanel = new BudgetPanel(data);
                contentPanel.add(budgetPanel, pages[i]);
            }
}
         add(contentPanel, BorderLayout.CENTER);
         cardLayout.show(contentPanel, "Dashboard");
            
    }
    
    
}
