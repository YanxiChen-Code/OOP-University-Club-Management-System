import java.util.List;

public interface DataStore {
    Student findStudent(String studentId);
    Club findClub(String clubId);
    Event findEvent(String eventId);
    List<Club> getClubs();
    List<Club> getClubsOf(Student student);
    void save();
    void load();
}