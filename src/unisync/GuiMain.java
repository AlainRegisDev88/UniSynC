package unisync;
import javax.swing.SwingUtilities;

public class GuiMain {
    public static void main(String[] args) {
        AppData data = new AppData();
        SwingUtilities.invokeLater(() -> {
            Mainframe frame = new Mainframe(data);
            frame.setVisible(true);
        });
    }
    
}
