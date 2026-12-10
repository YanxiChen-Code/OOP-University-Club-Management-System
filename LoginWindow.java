import java.awt.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import javax.swing.*;

@SuppressWarnings("serial")
public final class LoginWindow extends JPanel {
    static final DataStore store = new FileDataStore();
    static final AuthController auth = new AuthController(store);
    static final JPanel screens = new JPanel(new BorderLayout());
    private static FileLock lock;
    private static ClubWindow clubs;

    private final JTextField studentId = new JTextField(18);
    private final JLabel message = new JLabel("Demo IDs: AC101, BB102, KT103, HA104");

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

    LoginWindow() {
        super(new GridBagLayout());
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        JLabel heading = new JLabel("University Clubs");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        form.add(heading);
        form.add(new JLabel("Student ID"));
        form.add(studentId);
        JButton login = new JButton("Log in");
        login.addActionListener(e -> enterStudentId(studentId.getText()));
        studentId.addActionListener(e -> login.doClick());
        form.add(login);
        form.add(message);
        add(form);
    }

    public void enterStudentId(String studentId) {
        Student student = auth.login(studentId);
        if (student == null) {
            message.setText("Student ID not found.");
            this.studentId.selectAll();
        } else {
            clubs = new ClubWindow(student);
            showScreen(clubs);
        }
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
