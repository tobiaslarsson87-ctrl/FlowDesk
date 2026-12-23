package se.tobias.flowdesk.users.user;
import jakarta.persistence.*;
import se.tobias.flowdesk.users.role.UserRole;

@Entity
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;          // BCrypt hash, never plain text

    @ManyToOne(optional = false)
    private UserRole userRole;

    //reserved
    public AppUser () {}

    //standard
    public AppUser(String username, String password, UserRole userRole) {
        this.username = username;
        this.password = password;
        this.userRole = userRole;
    }

    //mockable
    public AppUser(Long userId, String username, String password, UserRole userRole) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.userRole = userRole;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    //get the clearance level directly
    public int getClearanceLevel () {
        return this.userRole.getClearanceLevel();
    }
}
