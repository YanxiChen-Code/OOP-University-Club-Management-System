import java.awt.*;
import javax.swing.*;

@SuppressWarnings("serial")
public final class LoginWindow extends JPanel {
    private final JTextField studentId = new JTextField(18);
    private final JLabel message = new JLabel("Demo IDs: AC101, BB102, KT103, HA104");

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
        Student student = App.auth.login(studentId);
        if (student == null) {
            message.setText("Student ID not found.");
            this.studentId.selectAll();
        } else {
            App.openClubs(student);
        }
    }
}
