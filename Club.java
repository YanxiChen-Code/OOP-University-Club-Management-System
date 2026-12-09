import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Club {
    private final String clubId;
    private final String name;
    private String category;
    private String description;
    private final List<Membership> memberships = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();

    Club(String clubId, String name, String description, String category) {
        this.clubId = clubId;
        this.name = name;
        updateInfo(description, category);
    }

    String getClubId() { 
        return clubId; 
    }
    String getName() { 
        return name; 
    }
    String getCategory() { 
        return category; 
    }
    String getDescription() { 
        return description; 
    }

    public List<Student> getLeaders() {
        List<Student> leaders = new ArrayList<>();
        for (Membership m : memberships) {
            if (m.getRole() == Role.LEADER) leaders.add(m.getStudent());
        }
        return leaders;
    }

    public List<Membership> getMemberships() { 
        return List.copyOf(memberships); 
    }
    public List<Event> getEvents() { 
        return List.copyOf(events); 
    }

    public void updateInfo(String description, String category) {
        if (description.isBlank() || category.isBlank()) {
            throw new IllegalArgumentException("Please enter a description and category.");
        }
        this.description = description.strip();
        this.category = category.strip();
    }

    public boolean matches(String keyword) {
        String text = name + " " + description + " " + category;
        return text.toLowerCase(Locale.ROOT).contains(keyword.strip().toLowerCase(Locale.ROOT));
    }

    //membership
    public Membership getMembership(Student student) {
        if (student == null) return null;
        for (Membership m : memberships) {
            if (m.getStudent().getStudentId().equals(student.getStudentId())) return m;
        }
        return null;
    }

    public boolean isMember(Student student) { 
        return getMembership(student) != null; 
    }

    public Membership addMember(Student student) {
        if (isMember(student)) throw new IllegalArgumentException("You are already a member.");
        Membership membership = new Membership(student, Role.MEMBER);
        memberships.add(membership);
        return membership;
    }

    public void removeMember(Student student) {
        Membership membership = getMembership(student);
        if (membership == null) throw new IllegalArgumentException("That student is not a member.");
        memberships.remove(membership);
        for (Event event : getUpcomingEvents()) event.removeRegistration(student);
    }

    //Events

    public Event getEvent(String eventId) {
        for (Event event : events) {
            if (event.getEventId().equals(eventId)) return event;
        }
        return null;
    }

    public List<Event> getUpcomingEvents() {
        List<Event> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Event event : events) {
            if (event.getDateTime().isAfter(now)) upcoming.add(event);
        }
        return upcoming;
    }

    public void addEvent(Event event) { 
        events.add(event); 
    }

    public void removeEvent(String eventId) { 
        events.remove(getEvent(eventId)); 
    }
}
