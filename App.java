import java.awt.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import javax.swing.*;

public final class App {
    static final DataStore store = new FileDataStore();
    static final AuthController auth = new AuthController(store);
    private static final JPanel screens = new JPanel(new BorderLayout());
    private static FileLock lock;
    private static ClubWindow clubs;
    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Files.createDirectories(Path.of("data"));
                FileChannel channel = FileChannel.open(Path.of("data", "clubs.lock"),
                        StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                lock = channel.tryLock();
                if (lock == null) throw new IOException("This program is already open.");
                store.load();
            } catch (IOException | RuntimeException error) {
                JOptionPane.showMessageDialog(null, error.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JFrame frame = new JFrame("University Club Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(screens);
            frame.setMinimumSize(new Dimension(820, 480));
            frame.setSize(940, 550);
            frame.setLocationRelativeTo(null);
            showScreen(new LoginWindow());
            frame.setVisible(true);
        });
    }

    static void openClubs(Student student) {
        clubs = new ClubWindow(student);
        showScreen(clubs);
    }

    static void backToClubs() {
        clubs.refresh();
        showScreen(clubs);
    }

    static void showScreen(JPanel screen) {
        screens.removeAll();
        screens.add(screen, BorderLayout.CENTER);
        screens.revalidate();
        screens.repaint();
    }
}
