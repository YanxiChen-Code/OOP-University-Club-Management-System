public class Membership {
    private final Student student;
    private Role role;

    public Membership(Student student, Role role) {
        this.student = student;
        this.role = role;
    }

    Student getStudent() { 
        return student; 
    }
    public Role getRole() { 
        return role; 
    }
    public void setRole(Role role) { 
        this.role = role; 
    }
}