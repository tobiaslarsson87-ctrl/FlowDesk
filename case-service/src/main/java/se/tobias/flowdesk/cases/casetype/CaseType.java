package se.tobias.flowdesk.cases.casetype;
import jakarta.persistence.*;

@Entity
public class CaseType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    //reserved
    public CaseType() {
    }

    //standard
    public CaseType(String name) {
        this.name = name;
    }

    //for mocks only
    public CaseType(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
