import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

@SuppressWarnings("serial")
public final class ClubWindow extends AppWindow {
    private final ClubController controller = new ClubController(App.store, App.auth);
    private final JTextField keyword = new JTextField(18);
    private final JList<String> clubList = new JList<>();
    private List<Club> displayedClubs;
    private final JTextArea details = new JTextArea();
    private Club selected;

    private final JButton joinButton = button("Join club", () -> join(selected.getClubId()));
    private final JButton leaveButton = button("Leave club", () -> leave(selected.getClubId()));
    private final JButton editButton = button("Edit club info", this::editForm);
    private final JButton membersButton = button("Manage members", () -> openMembers(selected.getClubId()));
    private final JButton eventsButton = button("Manage events", this::manageEvents);

    public ClubWindow(Student student) {
        super(student);
        heading.setText("Clubs");
        toolbar.add(new JLabel("Find a club"));
        toolbar.add(keyword);
        toolbar.add(button("Search", () -> search(keyword.getText())));
        keyword.addActionListener(e -> search(keyword.getText()));
        toolbar.add(button("Show all", this::browseClubs));

        clubList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clubList.setFixedCellHeight(32);
        clubList.addListSelectionListener(e -> {
            int index = clubList.getSelectedIndex();
            if (!e.getValueIsAdjusting() && index >= 0) {
                selectClub(displayedClubs.get(index).getClubId());
            }
        });
        JScrollPane listPane = new JScrollPane(clubList);
        listPane.setPreferredSize(new Dimension(205, 250));
        add(listPane, BorderLayout.WEST);

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setMargin(new Insets(14, 14, 14, 14));
        details.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JPanel right = new JPanel(new BorderLayout(8, 10));
        right.add(new JScrollPane(details), BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(2, 3, 8, 8));
        actions.add(joinButton);
        actions.add(leaveButton);
        actions.add(button("My upcoming events", () -> {
            boolean member = false;
            for (Club club : controller.getAllClubs()) {
                if (club.isMember(student)) member = true;
            }
            if (!member) {
                showMessage("Only club members can view upcoming events.");
                return;
            }
            EventWindow window = new EventWindow(student);
            window.viewUpcomingEvents();
            App.showScreen(window);
        }));
        actions.add(editButton);
        actions.add(membersButton);
        actions.add(eventsButton);
        right.add(actions, BorderLayout.SOUTH);
        add(right, BorderLayout.CENTER);
        browseClubs();
    }

    public void browseClubs() {
        keyword.setText("");
        displayClubs(controller.getAllClubs());
    }

    public void search(String keyword) {
        displayClubs(controller.searchClubs(keyword));
    }

    private void displayClubs(List<Club> clubs) {
        displayedClubs = clubs;
        String[] names = new String[clubs.size()];
        for (int i = 0; i < clubs.size(); i++) names[i] = clubs.get(i).getName();
        clubList.setListData(names);
        if (clubs.isEmpty()) {
            selected = null;
            refresh();
            showMessage("No clubs found.");
        } else {
            clubList.setSelectedIndex(0);
            showMessage(" ");
        }
    }

    public void selectClub(String clubId) {
        selected = controller.getClubDetails(clubId);
        refresh();
        showMessage(" ");
    }

    @Override
    public void refresh() {
        boolean member = selected != null && selected.isMember(student);
        joinButton.setEnabled(selected != null && !member);
        leaveButton.setEnabled(member);
        boolean canManage = App.auth.isLeaderOf(student, selected);
        editButton.setEnabled(canManage);
        membersButton.setEnabled(canManage);
        eventsButton.setEnabled(canManage);
        if (selected == null) {
            details.setText("Try another search or click Show all.");
            return;
        }

        String role = member ? selected.getMembership(student).getRole().toString() : "Not a member";
        List<String> names = new ArrayList<>();
        for (Student leader : selected.getLeaders()) {
            names.add(leader.getName());
        }
        String leaders = names.isEmpty() ? "None" : String.join(", ", names);
        details.setText(selected.getName() + "  /  " + selected.getCategory()
                + "\n\n" + selected.getDescription() + "\n\nLeaders: " + leaders + "\nYour role: " + role);
        details.setCaretPosition(0);
    }

    public void join(String clubId) {
        boolean joined = controller.joinClub(student, clubId);
        refresh();
        showMessage(joined ? "You joined the club." : "You are already a member.");
    }

    public void leave(String clubId) {
        if (confirm("Leave this club and cancel your upcoming registrations here?")) confirmLeave(clubId);
    }

    public void confirmLeave(String clubId) {
        controller.leaveClub(student, clubId);
        refresh();
        showMessage("You left the club.");
    }

    private void editForm() {
        JTextField description = new JTextField(selected.getDescription(), 32);
        JTextField category = new JTextField(selected.getCategory(), 32);
        Object[] fields = {"Description", description, "Category", category};
        int result = JOptionPane.showConfirmDialog(this, fields, "Edit club information",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            editClubInfo(selected.getClubId(), description.getText(), category.getText());
        }
    }

    public void editClubInfo(String clubId, String description, String category) {
        if (description.isBlank() || category.isBlank()) {
            showMessage("Enter a description and category.");
            return;
        }
        boolean updated = controller.updateClubInfo(student, clubId, description, category);
        refresh();
        showMessage(updated ? "Club information saved." : "Only this club's leaders can edit it.");
    }

    public void openMembers(String clubId) {
        List<Membership> members = controller.getMembers(student, clubId);
        String[] rows = new String[members.size()];
        for (int i = 0; i < members.size(); i++) {
            Membership membership = members.get(i);
            Student person = membership.getStudent();
            rows[i] = person.getName() + " (" + person.getStudentId() + ")  |  "
                    + membership.getRole();
        }
        JList<String> list = new JList<>(rows);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(7);
        list.setSelectedIndex(0);
        String[] choices = {"Change role", "Remove member", "Close"};
        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(list), selected.getName() + " members",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choices, "Close");
        if (list.isSelectionEmpty() || choice < 0 || choice == 2) return;
        Membership target = members.get(list.getSelectedIndex());
        String id = target.getStudent().getStudentId();
        if (choice == 0) {
            Role role = (Role) JOptionPane.showInputDialog(this, "Role for " + target.getStudent().getName(),
                    "Change role", JOptionPane.PLAIN_MESSAGE, null, Role.values(), target.getRole());
            if (role != null) changeRole(id, role);
        } else if (choice == 1 && confirm("Remove " + target.getStudent().getName() + " and their upcoming registrations?")) {
            removeMember(id);
        }
    }

    public void changeRole(String memberId, Role role) {
        controller.changeMemberRole(selected, memberId, role);
        refresh();
        showMessage("Role updated for " + memberId + ".");
    }

    public void removeMember(String memberId) {
        controller.removeMember(selected, memberId);
        refresh();
        showMessage("Member removed.");
    }

    private void manageEvents() {
        EventWindow window = new EventWindow(student);
        window.openClubEvents(selected.getClubId());
        App.showScreen(window);
    }
}
