public class AuthController {
    private final DataStore store;
    private Student currentStudent;

    AuthController(DataStore store) {
        this.store = store;
    }

    public Student login(String studentId) {
        currentStudent = store.findStudent(studentId);
        return currentStudent;
    }

    public boolean isLeaderOf(Student student, Club club) {
        if (student == null || club == null || student != currentStudent) {
            return false;
        }
        Membership membership = club.getMembership(student);
        return membership != null && membership.getRole() == Role.LEADER;
    }

    void checkLeader(Club club) {
        if (!isLeaderOf(currentStudent, club)) {
            throw new IllegalArgumentException("Only this club's leaders can do that.");
        }
    }
}