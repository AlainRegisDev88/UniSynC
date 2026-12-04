package unisync;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class GuiMain {

    // The reason loading failed, or null if it worked.
    private static String loadError = null;

    public static void main(String[] args) {
        // data is used inside the lambda below, so it must be effectively final.
        // That is why loading happens in its own method: data is assigned exactly once, here.
        AppData data = loadData();
        boolean saveOnExit = (loadError == null);

        SwingUtilities.invokeLater(() -> {
            Mainframe frame = new Mainframe(data, saveOnExit);
            frame.setVisible(true);
            if (!saveOnExit) {
                JOptionPane.showMessageDialog(frame,
                        "Error: could not load saved data: " + loadError
                                + "\nThis session will not be saved, so the file stays safe.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Loads the same way as Main. On error it returns an empty AppData, so the window still opens.
    private static AppData loadData() {
        try {
            Database.createTables();
            return DataStore.loadAll();
        } catch (SQLException e) {
            loadError = e.getMessage();
        } catch (IllegalArgumentException e) {
            // A saved row broke a model rule, for example the file was edited by hand.
            loadError = e.getMessage();
        }
        return new AppData();
    }
}
