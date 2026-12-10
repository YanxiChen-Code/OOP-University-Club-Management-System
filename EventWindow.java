import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

@SuppressWarnings("serial")
public final class EventWindow extends AppWindow {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private final EventController controller = new EventController(LoginWindow.store, LoginWindow.auth);
    private final JList<String> eventList = new JList<>();
    private List<Event> events;
    private Club managedClub;

    public EventWindow(Student student) {
        super(student);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventList.setFixedCellHeight(34);
        add(new JScrollPane(eventList), BorderLayout.CENTER);
    }

    public void viewUpcomingEvents() {
        managedClub = null;
        heading.setText("My upcoming events");
        toolbar.removeAll();
        toolbar.add(button("Back to clubs", LoginWindow::backToClubs));
        toolbar.add(eventButton("Register", event -> register(event.getEventId())));
        toolbar.add(eventButton("Cancel registration", event -> cancelRegistration(event.getEventId())));
        refresh();
    }

    public void openClubEvents(String clubId) {
        managedClub = LoginWindow.store.findClub(clubId);
        heading.setText(managedClub.getName() + " events");
        toolbar.removeAll();
        toolbar.add(button("Back to clubs", LoginWindow::backToClubs));
        toolbar.add(button("Create event", () -> eventForm(null)));
        toolbar.add(eventButton("Edit event", this::eventForm));
        toolbar.add(eventButton("Cancel event", event -> {
            if (confirm("Cancel " + event.getTitle() + " and all registrations?")) cancelEvent(event.getEventId());
        }));
        refresh();
    }

    @Override
    public void refresh() {
        if (managedClub == null) {
            events = controller.getUpcomingEvents(student);
        } else {
            events = controller.getClubEvents(student, managedClub.getClubId());
        }
        displayEvents();
    }

    private void displayEvents() {
        int index = eventList.getSelectedIndex();
        String[] rows = new String[events.size()];
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            rows[i] = event.getTitle() + "  |  " + event.getDateTime().format(FORMAT)
                    + "  |  " + event.getLocation() + "  |  Seats taken: "
                    + event.getRegistrations().size() + "/" + event.getCapacity();
            if (managedClub == null) {
                rows[i] = controller.getHostName(event) + "  |  " + rows[i];
                if (event.isRegistered(student)) rows[i] += "  |  Registered";
            } else if (!event.getDateTime().isAfter(LocalDateTime.now())) {
                rows[i] += "  |  Past";
            }
        }
        eventList.setListData(rows);
        if (!events.isEmpty()) eventList.setSelectedIndex(Math.max(0, Math.min(index, events.size() - 1)));
        showMessage(events.isEmpty() ? "No events to display." : " ");
    }

    private JButton eventButton(String label, Consumer<Event> action) {
        return button(label, () -> {
            int index = eventList.getSelectedIndex();
            if (index >= 0) action.accept(events.get(index));
            else showMessage("Select an event first.");
        });
    }

    public void register(String eventId) {
        String message = controller.registerForEvent(student, eventId);
        refresh();
        showMessage(message);
    }

    public void cancelRegistration(String eventId) {
        boolean cancelled = controller.cancelRegistration(student, eventId);
        refresh();
        showMessage(cancelled ? "Registration cancelled." : "You are not registered for this event.");
    }

    private void eventForm(Event event) {
        boolean creating = event == null;
        if (!creating && !event.getDateTime().isAfter(LocalDateTime.now())) {
            showMessage("Only upcoming events can be edited.");
            return;
        }
        JTextField title = new JTextField(28);
        JTextField location = new JTextField(28);
        JTextField date = new JTextField(LocalDate.now().plusDays(1).atTime(17, 0).format(FORMAT));
        JTextField capacity = new JTextField("10");
        if (!creating) {
            title.setText(event.getTitle());
            location.setText(event.getLocation());
            date.setText(event.getDateTime().format(FORMAT));
            capacity.setText(String.valueOf(event.getCapacity()));
        }

        Object[] fields = {"Title", title, "Start (YYYY-MM-DD HH:MM, 24-hour time)", date,
                "Location", location, "Capacity", capacity};
        String caption = creating ? "Create event" : "Edit event";
        while (JOptionPane.showConfirmDialog(this, fields, caption,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime start = LocalDateTime.parse(date.getText().strip(), FORMAT);
                int seats = Integer.parseInt(capacity.getText().strip());
                if (title.getText().isBlank() || location.getText().isBlank()) {
                    JOptionPane.showMessageDialog(this, "Enter a title and location.");
                } else if (!start.isAfter(LocalDateTime.now())) {
                    JOptionPane.showMessageDialog(this, "Choose a future date.");
                } else if (seats < 1 || (!creating && seats < event.getRegistrations().size())) {
                    JOptionPane.showMessageDialog(this, "Capacity must be positive and cover existing registrations.");
                } else {
                    if (creating) createEvent(title.getText(), start, location.getText(), seats);
                    else editEvent(event.getEventId(), title.getText(), start, location.getText(), seats);
                    return;
                }
            } catch (DateTimeParseException | NumberFormatException error) {
                JOptionPane.showMessageDialog(this, "Use YYYY-MM-DD HH:MM for the date and a whole number for capacity.");
            }
        }
    }

    public void createEvent(String title, LocalDateTime dateTime, String location, int capacity) {
        Event created = controller.createEvent(managedClub, title, dateTime, location, capacity);
        refresh();
        eventList.setSelectedIndex(events.indexOf(created));
        eventList.ensureIndexIsVisible(eventList.getSelectedIndex());
        showMessage("Event created.");
    }

    public void editEvent(String eventId, String title, LocalDateTime dateTime, String location, int capacity) {
        boolean edited = controller.editEvent(managedClub, eventId, title, dateTime, location, capacity);
        refresh();
        showMessage(edited ? "Event updated." : "Choose an upcoming event in a club you lead.");
    }

    public void cancelEvent(String eventId) {
        boolean cancelled = controller.cancelEvent(managedClub, eventId);
        refresh();
        showMessage(cancelled ? "Event cancelled." : "Choose an upcoming event in a club you lead.");
    }
}
