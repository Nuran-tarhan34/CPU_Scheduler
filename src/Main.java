import gui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Swing EDT üzerinde başlat
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}