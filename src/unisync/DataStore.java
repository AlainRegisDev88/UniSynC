package unisync;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// Moves the whole AppData into and out of the database. All static, like Database.
public class DataStore {

    // ---------- saving ----------

    // Deletes every row, then re-inserts everything, in one transaction.
    // If anything fails, the transaction is rolled back, so the old data stays exactly as it was.
    public static void saveAll(AppData data) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                clearAll(conn);
                // Parents first, so every foreign key points at a row that already exists.
                saveClubs(conn, data);
                saveMembers(conn, data);
                saveClubMembers(conn, data);
                saveVenues(conn, data);
                Set<String> skippedEvents = saveEvents(conn, data);
                saveExpenses(conn, data, skippedEvents);
                saveRegistrations(conn, data, skippedEvents);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e; // the caller still hears about the failure
            }
        }
    }

    // Children first, or the foreign keys would block the deletes.
    private static void clearAll(Connection conn) throws SQLException {
        String[] tables = {"expenses", "event_registrations", "club_members",
            "events", "venues", "members", "clubs"};
        try (Statement st = conn.createStatement()) {
            for (String table : tables) {
                st.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    // Always ? placeholders, never string concatenation: a name like O'Brien can't break the SQL,
    // and it prevents SQL injection.
    private static void saveClubs(Connection conn, AppData data) throws SQLException {
        String sql = "INSERT INTO clubs (club_id, name, description) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Club c : data.getClubs()) {
                ps.setString(1, c.getClubId());
                ps.setString(2, c.getName());
                ps.setString(3, c.getDescription());
                ps.executeUpdate();
            }
        }
    }

    private static void saveMembers(Connection conn, AppData data) throws SQLException {
        String sql = "INSERT INTO members (member_id, name, email, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Member m : data.getMembers()) {
                ps.setString(1, m.getMemberId());
                ps.setString(2, m.getName());
                ps.setString(3, m.getEmail());
                ps.setString(4, m.getMemberRole());
                ps.executeUpdate();
            }
        }
    }

    // Saved from the clubs' side only. The link is two-way, so saving it from the members'
    // side as well would insert every row twice and break the primary key.
    private static void saveClubMembers(Connection conn, AppData data) throws SQLException {
        String sql = "INSERT INTO club_members (club_id, member_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Club c : data.getClubs()) {
                for (Member m : c.getMembers()) {
                    ps.setString(1, c.getClubId());
                    ps.setString(2, m.getMemberId());
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void saveVenues(Connection conn, AppData data) throws SQLException {
        String sql = "INSERT INTO venues (venue_id, name, capacity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Venue v : data.getVenues()) {
                ps.setString(1, v.getVenueId());
                ps.setString(2, v.getName());
                ps.setInt(3, v.getCapacity());
                ps.executeUpdate();
            }
        }
    }

    // One INSERT per event type. Each lists the common columns plus its own columns only,
    // so the other types' columns are not mentioned and become NULL automatically.
    // Returns the IDs of skipped events, so their expenses and registrations are skipped too.
    private static Set<String> saveEvents(Connection conn, AppData data) throws SQLException {
        String common = "event_id, type, name, date, capacity, club_id, venue_id, allocated_amount, booked";
        String workshopSql = "INSERT INTO events (" + common
                + ", facilitator_name, facilitator_fee, material_cost)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String fundraiserSql = "INSERT INTO events (" + common
                + ", target_amount, amount_raised, setup_cost, publicity_cost)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String competitionSql = "INSERT INTO events (" + common
                + ", prize_amount, num_judges, fee_per_judge)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Set<String> skipped = new HashSet<>();
        try (PreparedStatement workshopPs = conn.prepareStatement(workshopSql);
             PreparedStatement fundraiserPs = conn.prepareStatement(fundraiserSql);
             PreparedStatement competitionPs = conn.prepareStatement(competitionSql)) {

            for (Event e : data.getEvents()) {
                // An event whose club or venue is gone would break a foreign key,
                // roll back the whole save and lose everything. Skip it instead.
                if (!data.getClubs().contains(e.getOrganizingClub())) {
                    System.out.println("Warning: event " + e.getEventId() + " skipped (its club was removed).");
                    skipped.add(e.getEventId());
                    continue;
                }
                if (!data.getVenues().contains(e.getVenue())) {
                    System.out.println("Warning: event " + e.getEventId() + " skipped (its venue was removed).");
                    skipped.add(e.getEventId());
                    continue;
                }

                // instanceof is fine here: the database layer needs the concrete type.
                // calculateCost() is where the program uses polymorphism.
                PreparedStatement ps;
                if (e instanceof Workshop w) {
                    ps = workshopPs;
                    setCommonColumns(ps, e, "Workshop");
                    ps.setString(10, w.getFacilitatorName());
                    ps.setDouble(11, w.getFacilitatorFee());
                    ps.setDouble(12, w.getMaterialCostPerPerson());
                } else if (e instanceof Fundraiser f) {
                    ps = fundraiserPs;
                    setCommonColumns(ps, e, "Fundraiser");
                    ps.setDouble(10, f.getTargetAmount());
                    ps.setDouble(11, f.getAmountRaised());
                    ps.setDouble(12, f.getSetupCost());
                    ps.setDouble(13, f.getPublicityCost());
                } else if (e instanceof Competition c) {
                    ps = competitionPs;
                    setCommonColumns(ps, e, "Competition");
                    ps.setDouble(10, c.getPrizeAmount());
                    ps.setInt(11, c.getNumberOfJudges());
                    ps.setDouble(12, c.getFeePerJudge());
                } else {
                    throw new SQLException("Unknown event type: " + e.getClass().getSimpleName());
                }
                ps.executeUpdate();
            }
        }
        return skipped;
    }

    private static void saveExpenses(Connection conn, AppData data, Set<String> skippedEvents)
            throws SQLException {
        String sql = "INSERT INTO expenses (event_id, description, amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Event e : data.getEvents()) {
                if (skippedEvents.contains(e.getEventId())) {
                    continue;
                }
                for (Map.Entry<String, Double> entry : e.getBudget().getExpenses().entrySet()) {
                    ps.setString(1, e.getEventId());
                    ps.setString(2, entry.getKey());
                    ps.setDouble(3, entry.getValue());
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void saveRegistrations(Connection conn, AppData data, Set<String> skippedEvents)
            throws SQLException {
        String sql = "INSERT INTO event_registrations (event_id, member_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Event e : data.getEvents()) {
                if (skippedEvents.contains(e.getEventId())) {
                    continue;
                }
                for (Member m : e.getRegisteredMembers()) {
                    // A member who is no longer in the list would break the foreign key.
                    if (!data.getMembers().contains(m)) {
                        continue;
                    }
                    ps.setString(1, e.getEventId());
                    ps.setString(2, m.getMemberId());
                    ps.executeUpdate();
                }
            }
        }
    }

    // Columns 1 to 9, shared by all three event types.
    private static void setCommonColumns(PreparedStatement ps, Event e, String type) throws SQLException {
        ps.setString(1, e.getEventId());
        ps.setString(2, type);
        ps.setString(3, e.getName());
        ps.setString(4, e.getDate().toString()); // stored as 2026-12-10
        ps.setInt(5, e.getCapacity());
        ps.setString(6, e.getOrganizingClub().getClubId());
        ps.setString(7, e.getVenue().getVenueId());
        ps.setDouble(8, e.getBudget().getAllocatedAmount());
        // == on purpose: does the venue hold THIS exact event on its date?
        // A cancelled booking gives 0, so loading does not re-book it.
        boolean booked = e.getVenue().getBookings().get(e.getDate()) == e;
        ps.setInt(9, booked ? 1 : 0);
    }

    // ---------- loading ----------

    // Loads parents first. The maps let later tables find objects by ID.
    // They are local variables passed as parameters, so nothing stale survives between loads.
    public static AppData loadAll() throws SQLException {
        AppData data = new AppData();
        Map<String, Club> clubsById = new HashMap<>();
        Map<String, Member> membersById = new HashMap<>();
        Map<String, Venue> venuesById = new HashMap<>();
        Map<String, Event> eventsById = new HashMap<>();

        try (Connection conn = Database.getConnection()) {
            loadClubs(conn, data, clubsById);
            loadMembers(conn, data, membersById);
            loadClubMembers(conn, clubsById, membersById);
            loadVenues(conn, data, venuesById);
            loadEvents(conn, data, clubsById, venuesById, eventsById);
            // Last, because they need both eventsById and membersById.
            loadExpenses(conn, eventsById);
            loadRegistrations(conn, eventsById, membersById);
        }
        return data;
    }

    // ORDER BY rowid keeps the rows in the order they were saved, so lists come back in the same order.
    private static void loadClubs(Connection conn, AppData data, Map<String, Club> clubsById)
            throws SQLException {
        String sql = "SELECT club_id, name, description FROM clubs ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Club club = new Club(rs.getString("club_id"), rs.getString("name"),
                        rs.getString("description"));
                data.getClubs().add(club);
                clubsById.put(club.getClubId(), club);
            }
        }
    }

    private static void loadMembers(Connection conn, AppData data, Map<String, Member> membersById)
            throws SQLException {
        String sql = "SELECT member_id, name, email, role FROM members ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                // The 4-argument constructor, so the role is kept.
                Member member = new Member(rs.getString("member_id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("role"));
                data.getMembers().add(member);
                membersById.put(member.getMemberId(), member);
            }
        }
    }

    private static void loadClubMembers(Connection conn, Map<String, Club> clubsById,
            Map<String, Member> membersById) throws SQLException {
        String sql = "SELECT club_id, member_id FROM club_members ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Club club = clubsById.get(rs.getString("club_id"));
                Member member = membersById.get(rs.getString("member_id"));
                // addMember updates both sides, so each member's clubs list is rebuilt too.
                club.addMember(member);
            }
        }
    }

    private static void loadVenues(Connection conn, AppData data, Map<String, Venue> venuesById)
            throws SQLException {
        String sql = "SELECT venue_id, name, capacity FROM venues ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Venue venue = new Venue(rs.getString("venue_id"), rs.getString("name"),
                        rs.getInt("capacity"));
                data.getVenues().add(venue);
                venuesById.put(venue.getVenueId(), venue);
            }
        }
    }

    private static void loadEvents(Connection conn, AppData data, Map<String, Club> clubsById,
            Map<String, Venue> venuesById, Map<String, Event> eventsById) throws SQLException {
        String sql = "SELECT * FROM events ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                // the common columns
                String id = rs.getString("event_id");
                String type = rs.getString("type");
                String name = rs.getString("name");
                LocalDate date = LocalDate.parse(rs.getString("date"));
                int capacity = rs.getInt("capacity");
                Club club = clubsById.get(rs.getString("club_id"));
                Venue venue = venuesById.get(rs.getString("venue_id"));
                Budget budget = new Budget(rs.getDouble("allocated_amount"));

                // the type column decides which subclass to build
                Event event;
                switch (type) {
                    case "Workshop":
                        event = new Workshop(id, name, date, capacity, club, venue, budget,
                                rs.getString("facilitator_name"), rs.getDouble("facilitator_fee"),
                                rs.getDouble("material_cost"));
                        break;
                    case "Fundraiser":
                        // amount_raised is loaded too, so donations are kept.
                        event = new Fundraiser(id, name, date, capacity, club, venue, budget,
                                rs.getDouble("target_amount"), rs.getDouble("amount_raised"),
                                rs.getDouble("setup_cost"), rs.getDouble("publicity_cost"));
                        break;
                    case "Competition":
                        event = new Competition(id, name, date, capacity, club, venue, budget,
                                rs.getDouble("prize_amount"), rs.getInt("num_judges"),
                                rs.getDouble("fee_per_judge"));
                        break;
                    default:
                        throw new SQLException("Unknown event type: " + type);
                }

                data.getEvents().add(event);
                club.addEvent(event);
                eventsById.put(id, event);

                // Rebuild the booking through the model's own rules.
                // One clash prints a warning but does not stop the whole load.
                if (rs.getInt("booked") == 1) {
                    try {
                        venue.bookVenue(date, event);
                    } catch (VenueBookingException ex) {
                        System.out.println("Warning: " + ex.getMessage());
                    }
                }
            }
        }
    }

    private static void loadExpenses(Connection conn, Map<String, Event> eventsById) throws SQLException {
        String sql = "SELECT event_id, description, amount FROM expenses ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Event event = eventsById.get(rs.getString("event_id"));
                // Goes through Budget's own validation.
                event.getBudget().recordExpense(rs.getString("description"), rs.getDouble("amount"));
            }
        }
    }

    private static void loadRegistrations(Connection conn, Map<String, Event> eventsById,
            Map<String, Member> membersById) throws SQLException {
        String sql = "SELECT event_id, member_id FROM event_registrations ORDER BY rowid";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Event event = eventsById.get(rs.getString("event_id"));
                Member member = membersById.get(rs.getString("member_id"));
                // The data was valid when saved, so this should always succeed.
                if (!event.registerMember(member)) {
                    System.out.println("Warning: could not register " + member.getName()
                            + " for " + event.getName() + " (the event is full).");
                }
            }
        }
    }
}
