import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventController {
    private Club managedClub;
    private final DataStore store;
    private final AuthController auth;

    EventController(DataStore store, AuthController auth) {
        this.store = store;
        this.auth = auth;
    }

    Club getManagedClub() { 
        return managedClub; 
    }

    public List<Event> getUpcomingEvents(Student student) {
        List<Event> events = new ArrayList<>();
        for (Club club : store.getClubsOf(student)) {
            events.addAll(club.getUpcomingEvents());
        }
        events.sort(Comparator.comparing(Event::getDateTime));
        return events;
    }

    Club hostClub(Event event) {
        for (Club club : store.getClubs()) {
            if (club.getEvent(event.getEventId()) == event) return club;
        }
        throw new IllegalArgumentException("Event not found.");
    }

    private Event memberEvent(Student student, String eventId) {
        Event event = store.findEvent(eventId);
        if (event == null || !event.getDateTime().isAfter(LocalDateTime.now())|| !hostClub(event).isMember(student)) {
            throw new IllegalArgumentException("Choose an upcoming event from one of your clubs.");
        }
        return event;
    }

    public String registerForEvent(Student student, String eventId) {
        Event event = memberEvent(student, eventId);
        if (event.isRegistered(student)) return "You are already registered.";
        if (event.isFull()) return "This event is full.";
        event.addRegistration(student);
        store.save();
        return "You are registered.";
    }

    public List<Event> getClubEvents(Student student, String clubId) {
        Club club = store.findClub(clubId);
        if (!auth.isLeaderOf(student, club)) throw new IllegalArgumentException("Access denied.");
        managedClub = club;
        return club.getEvents();
    }

    public Event createEvent(Club club, String title, LocalDateTime dateTime, String location, int capacity) {
        auth.checkLeader(club);
        Event event = new Event(title, dateTime, location, capacity);
        club.addEvent(event);
        store.save();
        return event;
    }

    public boolean editEvent(Club club, String eventId, String title, LocalDateTime dateTime, String location, int capacity) {
        Event event = upcomingLeaderEvent(club, eventId);
        if (event == null) {
            return false;
        }
        event.update(title, dateTime, location, capacity);
        store.save();
        return true;   
    }

    public boolean cancelEvent(Club club, String eventId) {
        Event event = upcomingLeaderEvent(club, eventId);
        if (event == null) {
            return false;
        }
        club.removeEvent(eventId);
        store.save();
        return true;
    }

    public boolean cancelRegistration(Student student, String eventId) {
        Event event = memberEvent(student, eventId);
        if (!event.isRegistered(student)) return false;
        event.removeRegistration(student);
        store.save();
        return true;
    }

    private Event leaderEvent(Club club, String eventId) {
        auth.checkLeader(club);
        Event event = club.getEvent(eventId);
        if (event == null || !event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Choose an upcoming event in this club.");
        }
        return event;
    }

    private Event upcomingLeaderEvent(Club club, String eventId) {
        auth.checkLeader(club);
        Event event = club.getEvent(eventId);
        if (event == null
                || !event.getDateTime().isAfter(LocalDateTime.now())) {
            return null;
        }
        return event;
    }
    
    String getHostName(Event event) {
        return hostClub(event).getName();
    }
}