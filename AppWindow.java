import java.awt.*;
import java.io.UncheckedIOException;
import javax.swing.*;

@SuppressWarnings("serial")
public abstract class AppWindow extends JPanel {
    protected final Student student;
    protected final JLabel heading = new JLabel();
    protected final JLabel status = new JLabel(" ");
    protected final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    AppWindow(Student student) {
        super(new BorderLayout(12, 16));
        this.student = student;
        setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        JPanel header = new JPanel(new BorderLayout(8, 16));
        header.add(heading, BorderLayout.WEST);
        JLabel account = new JLabel(student.getName() + " (" + student.getStudentId() + ")");
        header.add(account, BorderLayout.EAST);
        header.add(toolbar, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);
    }

    public abstract void refresh();

    public void showMessage(String text) { status.setText(text); }

    protected JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
            } catch (UncheckedIOException error) {
                refresh();
                showMessage("Could not save changes to the data file.");
            }
        });
        return button;
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
