package unisync;

import javax.swing.*;
import java.awt.*;

public class Mainframe extends JFrame{

    private AppData data;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardPanel dashboardPanel;
    private ClubPanel clubPanel;
    private VenuePanel venuePanel;
    private EventPanel eventPanel;
    private MemberPanel memberPanel;
    private BudgetPanel budgetPanel;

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


        // where different pages will be displayed
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // creating the six panels
        dashboardPanel = new DashboardPanel(data);
        clubPanel = new ClubPanel(data);
        venuePanel = new VenuePanel(data);
        eventPanel = new EventPanel(data);
        memberPanel = new MemberPanel(data);
        budgetPanel = new BudgetPanel(data);

        contentPanel.add(dashboardPanel, "Dashboard");
        contentPanel.add(clubPanel, "Clubs");
        contentPanel.add(venuePanel, "Venues");
        contentPanel.add(eventPanel, "Events");
        contentPanel.add(memberPanel, "Members");
        contentPanel.add(budgetPanel, "Budgets");

        

        add(contentPanel, BorderLayout.CENTER);
        cardLayout.show(contentPanel, "Dashboard");
            
    }
    
    
}
