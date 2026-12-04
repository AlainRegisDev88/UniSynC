package unisync;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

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

    // ---------- loading ----------

    // Loads parents first. The maps let later tables find objects by ID.
    // They are local variables passed as parameters, so nothing stale survives between loads.
    public static AppData loadAll() throws SQLException {
        AppData data = new AppData();
        Map<String, Club> clubsById = new HashMap<>();
        Map<String, Member> membersById = new HashMap<>();

        try (Connection conn = Database.getConnection()) {
            loadClubs(conn, data, clubsById);
            loadMembers(conn, data, membersById);
            loadClubMembers(conn, clubsById, membersById);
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
}
