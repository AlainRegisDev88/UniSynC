package unisync;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Utility class (all static, like InputHelper): opens connections and creates the tables.
public class Database {

    // Relative path: the file is created in the folder the program is run from (the project root).
    private static final String URL = "jdbc:sqlite:unisync.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        // SQLite ignores foreign keys unless they are switched on for every connection.
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void createTables() throws SQLException {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            // Parent tables first, so the REFERENCES targets already exist.
            st.execute("CREATE TABLE IF NOT EXISTS clubs ("
                    + "club_id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "description TEXT)");

            st.execute("CREATE TABLE IF NOT EXISTS members ("
                    + "member_id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "email TEXT NOT NULL, "
                    + "role TEXT NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS club_members ("
                    + "club_id TEXT REFERENCES clubs(club_id), "
                    + "member_id TEXT REFERENCES members(member_id), "
                    + "PRIMARY KEY (club_id, member_id))");

            st.execute("CREATE TABLE IF NOT EXISTS venues ("
                    + "venue_id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "capacity INTEGER NOT NULL)");

            // Single-table inheritance: one row per event, with a type column.
            // The subclass columns stay NULL for the other types (a Workshop row has no prize).
            st.execute("CREATE TABLE IF NOT EXISTS events ("
                    + "event_id TEXT PRIMARY KEY, "
                    + "type TEXT NOT NULL, "
                    + "name TEXT, "
                    + "date TEXT, "
                    + "capacity INTEGER, "
                    + "club_id TEXT REFERENCES clubs(club_id), "
                    + "venue_id TEXT REFERENCES venues(venue_id), "
                    + "allocated_amount REAL, "
                    + "booked INTEGER, "
                    // Workshop
                    + "facilitator_name TEXT, "
                    + "facilitator_fee REAL, "
                    + "material_cost REAL, "
                    // Fundraiser
                    + "target_amount REAL, "
                    + "amount_raised REAL, "
                    + "setup_cost REAL, "
                    + "publicity_cost REAL, "
                    // Competition
                    + "prize_amount REAL, "
                    + "num_judges INTEGER, "
                    + "fee_per_judge REAL)");

            st.execute("CREATE TABLE IF NOT EXISTS event_registrations ("
                    + "event_id TEXT REFERENCES events(event_id), "
                    + "member_id TEXT REFERENCES members(member_id), "
                    + "PRIMARY KEY (event_id, member_id))");

            // Budget stores expenses in a Map, so a description is unique per event.
            st.execute("CREATE TABLE IF NOT EXISTS expenses ("
                    + "event_id TEXT REFERENCES events(event_id), "
                    + "description TEXT, "
                    + "amount REAL, "
                    + "PRIMARY KEY (event_id, description))");
        }
    }
}
