import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FileDataStore implements DataStore {
    private final Path file = Path.of("data", "clubs.dat");
    private final List<Club> clubs = new ArrayList<>();
    private final List<Student> students = List.of(new Student("AC101", "Alex"), new Student("BB102", "Bob"), new Student("KT103", "Kate"), new Student("HA104", "Henry"));
    
    @Override
    public Student findStudent(String studentId) {
        if (studentId == null) return null;

        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(studentId.strip())) {
                return student;
            }
        }
        return null;
    }

    @Override
    public Club findClub(String clubId) {
        for (Club club : clubs) {
            if (club.getClubId().equals(clubId)) {
                return club;
            }
        }
        return null;
    }

    @Override
    public Event findEvent(String eventId) {
        for (Club club : clubs) {
            Event event = club.getEvent(eventId);
            if (event != null) return event;
        }
        return null;
    }

    @Override
    public List<Club> getClubs() {
        return List.copyOf(clubs);
    }

    @Override
    public List<Club> getClubsOf(Student student) {
        List<Club> result = new ArrayList<>();
        for (Club club : clubs) {
            if (club.isMember(student)) {
                result.add(club);
            }
        }
        return result;
    }

    @Override
    public void save() {
         try {
            Files.createDirectories(file.getParent());

            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
                out.writeInt(clubs.size());

                for (Club club : clubs) {
                    out.writeUTF(club.getClubId());
                    out.writeUTF(club.getName());
                    out.writeUTF(club.getDescription());
                    out.writeUTF(club.getCategory());
                    out.writeInt(club.getMemberships().size());
                    for (Membership member : club.getMemberships()) {
                        out.writeUTF(member.getStudent().getStudentId());
                        out.writeUTF(member.getRole().name());
                    }

                    out.writeInt(club.getEvents().size());
                    for (Event event : club.getEvents()) {
                        out.writeUTF(event.getEventId());
                        out.writeUTF(event.getTitle());
                        out.writeUTF(event.getDateTime().toString());
                        out.writeUTF(event.getLocation());
                        out.writeInt(event.getCapacity());
                        out.writeInt(event.getRegistrations().size());
                        for (Registration registration : event.getRegistrations()) {
                            out.writeUTF(registration.getStudent().getStudentId());
                        }
                    }
                }
            }
        } catch (IOException error) {
            throw new UncheckedIOException("Could not save the club data.", error);
        }
    }

    @Override
    public void load() {
        clubs.clear();
        if (Files.notExists(file)) {
            createSampleClubs();
            save();
            return;
        }
        try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
            int clubCount = in.readInt();
            for (int i = 0; i < clubCount; i++) {
                clubs.add(readClub(in));
            }
        } catch (IOException | RuntimeException error) {
            throw new IllegalStateException("Could not load the club data.", error);
        }
    }

    private Student readStudent(DataInputStream in) throws IOException {
        String studentId = in.readUTF();
        Student student = findStudent(studentId);
        if (student == null) {
            throw new IOException("Student not found: " + studentId);
        }
        return student;
    }

    private Club readClub(DataInputStream in) throws IOException {
        Club club = new Club(in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF());
        int memberCount = in.readInt();
        for (int i = 0; i < memberCount; i++) {
            Student student = readStudent(in);
            Role role = Role.valueOf(in.readUTF());
            club.addMember(student).setRole(role);
        }
        int eventCount = in.readInt();
        for (int i = 0; i < eventCount; i++) {
            Event event = new Event(
                    in.readUTF(),
                    in.readUTF(),
                    LocalDateTime.parse(in.readUTF()),
                    in.readUTF(),
                    in.readInt()
            );
            int registrationCount = in.readInt();
            for (int j = 0; j < registrationCount; j++) {
                event.addRegistration(readStudent(in));
            }
            club.addEvent(event);
        }
        return club;
    }

    //Use for testing
    private void createSampleClubs() {
        Club coding = new Club("1", "Coding Club", "Build small programs together.", "Technology");
        coding.addMember(findStudent("AC101")).setRole(Role.LEADER);
        LocalDateTime nextWeek = LocalDate.now().plusWeeks(1).atTime(17, 0);
        coding.addEvent(new Event("Coding Conversation", nextWeek, "Lab 2", 2));

        Club culture = new Club("2", "Chinese Art Club", "Watch and discuss Chinese art culture.", "Arts");
        culture.addMember(findStudent("BB102")).setRole(Role.LEADER);
        culture.addMember(findStudent("AC101"));
        clubs.add(coding);
        clubs.add(culture);
    }
}
