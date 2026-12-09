import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Event {
    private final String eventId;
    private String title;
    private LocalDateTime dateTime;
    private String location;
    private int capacity;
    private final List<Registration> registrations = new ArrayList<>();

    public Event(String title, LocalDateTime dateTime, String location, int capacity) {
        eventId = UUID.randomUUID().toString();
        update(title, dateTime, location, capacity);
    }

    Event(String eventId, String title, LocalDateTime dateTime, String location, int capacity) {
        this.eventId = eventId;
        this.title = title;
        this.dateTime = dateTime;
        this.location = location;
        this.capacity = capacity;
    }

    String getEventId() { 
        return eventId; 
    }
    String getTitle() { 
        return title; 
    }
    LocalDateTime getDateTime() { 
        return dateTime; 
    }
    String getLocation() { 
        return location; 
    }
    int getCapacity() { 
        return capacity; 
    }
    List<Registration> getRegistrations() { 
        return List.copyOf(registrations); 
    }

    public void update(String title, LocalDateTime dateTime, String location, int capacity) {
        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("The event must be in the future.");
        }
        if (title.isBlank() || location.isBlank()) throw new IllegalArgumentException("Enter a title and location.");
        if (capacity < 1 || capacity < registrations.size()) {
            throw new IllegalArgumentException("Capacity must be positive and cover existing registrations.");
        }
        this.title = title.strip();
        this.dateTime = dateTime;
        this.location = location.strip();
        this.capacity = capacity;
    }

    public boolean isFull() { 
        return registrations.size() >= capacity; 
    }

    public boolean isRegistered(Student student) {
        for (Registration r : registrations) {
            if (r.getStudent().getStudentId().equals(student.getStudentId())) return true;
        }
        return false;
    }

    public Registration addRegistration(Student student) {
        if (isRegistered(student)){
            throw new IllegalArgumentException("You are already registered.");
        } 
        if (isFull()) {
            throw new IllegalArgumentException("This event is full.");
        }
        Registration registration = new Registration(student);
        registrations.add(registration);
        return registration;
    }

    public void removeRegistration(Student student) {
        registrations.removeIf(r -> r.getStudent().getStudentId().equals(student.getStudentId()));
    }
}