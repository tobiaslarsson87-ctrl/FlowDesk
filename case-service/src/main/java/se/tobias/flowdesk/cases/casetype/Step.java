package se.tobias.flowdesk.cases.casetype;
import jakarta.persistence.*;

@Entity
public class Step {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    private CaseType caseType;

    @Column(nullable = false)
    private boolean startStep;

    //reserved
    public Step() {
    }

    //standard
    public Step(String name, CaseType caseType, boolean startStep) {
        this.name = name;
        this.caseType = caseType;
        this.startStep = startStep;
    }

    //for mocks only
    public Step(Long id, String name, CaseType caseType, boolean startStep) {
        this.id = id;
        this.name = name;
        this.caseType = caseType;
        this.startStep = startStep;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CaseType getCaseType() {
        return caseType;
    }

    public boolean isStartStep() {
        return startStep;
    }
}
