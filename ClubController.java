import java.util.ArrayList;
import java.util.List;

public class ClubController {
    private final DataStore store;
    private final AuthController auth;

    ClubController(DataStore store, AuthController auth) {
        this.store = store;
        this.auth = auth;
    }

    public List<Club> getAllClubs() { 
        return store.getClubs(); 
    }

    public List<Club> searchClubs(String keyword) {
        List<Club> matches = new ArrayList<>();
        for (Club club : store.getClubs()) {
            if (club.matches(keyword)) matches.add(club);
        }
        return matches;
    }

    public Club getClubDetails(String clubId) {
        Club club = store.findClub(clubId);
        if (club == null) throw new IllegalArgumentException("Club not found.");
        return club;
    }

    public boolean joinClub(Student student, String clubId) {
        Club club = getClubDetails(clubId);
        if (club.isMember(student)) return false;
        club.addMember(student);
        store.save();
        return true;
    }

    public void leaveClub(Student student, String clubId) {
        Club club = getClubDetails(clubId);
        club.removeMember(student);
        store.save();
    }

    public boolean updateClubInfo(Student student, String clubId, String description, String category) {
        Club club = getClubDetails(clubId);
        if (!auth.isLeaderOf(student, club)) return false;
        club.updateInfo(description, category);
        store.save();
        return true;
    }

    public List<Membership> getMembers(Student student, String clubId) {
        Club club = getClubDetails(clubId);
        if (!auth.isLeaderOf(student, club)) throw new IllegalArgumentException("Access denied.");
        return club.getMemberships();
    }

    public void changeMemberRole(Club club, String memberId, Role role) {
        auth.checkLeader(club);
        Student member = store.findStudent(memberId);
        Membership membership = club.getMembership(member);
        if (membership == null) throw new IllegalArgumentException("Member not found.");
        membership.setRole(role);
        store.save();
    }

    public void removeMember(Club club, String memberId) {
        auth.checkLeader(club);
        Student member = store.findStudent(memberId);
        club.removeMember(member);
        store.save();
    }

}
