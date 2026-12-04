package unisync;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

public class Mainframe extends JFrame{

    private AppData data;
    // false when the saved data could not be loaded, so an empty session never overwrites the file
    private boolean saveOnExit;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private DashboardPanel dashboardPanel;
    private ClubPanel clubPanel;
    private VenuePanel venuePanel;
    private EventPanel eventPanel;
    private MemberPanel memberPanel;
    private BudgetPanel budgetPanel;

    public Mainframe(AppData data, boolean saveOnExit) {

        this.data = data;
        this.saveOnExit = saveOnExit;

        // the main window
        setTitle("UniSynC - University Sync Club");
        setSize(1100,700);
        // The X button saves first, the same as the Exit button.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Application heading
        JLabel heading = new JLabel("UniSynC");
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
                    saveAndExit();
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

    // Used by both ways out: the Exit button and the window's X.
    private void saveAndExit() {
        if (!saveOnExit) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "The saved data could not be loaded, so this session will not be saved. Exit anyway?",
                    "Exit", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
            return;
        }

        try {
            DataStore.saveAll(data);
            System.exit(0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: could not save: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            int answer = JOptionPane.showConfirmDialog(this, "Exit without saving?",
                    "Exit", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }
    
    
}
