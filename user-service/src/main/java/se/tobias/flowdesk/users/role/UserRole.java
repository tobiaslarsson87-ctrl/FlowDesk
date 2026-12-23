package se.tobias.flowdesk.users.role;
import jakarta.persistence.*;

@Entity
public class UserRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;              //  for example – "Technician"

    @Column(nullable = false)
    private int clearanceLevel;       // 0–5

    //reserved
    public UserRole () {}

    //standard
    public UserRole(String name, int clearanceLevel) {
        this.name = name;
        this.clearanceLevel = clearanceLevel;
    }

    //mockable
    public UserRole(Long id, String name, int clearanceLevel) {
        this.id = id;
        this.name = name;
        this.clearanceLevel = clearanceLevel;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getClearanceLevel() {
        return clearanceLevel;
    }
}
