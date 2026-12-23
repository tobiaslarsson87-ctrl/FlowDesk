package se.tobias.flowdesk.cases.workflow;
import jakarta.persistence.*;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.Step;

@Entity
public class Transition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Step fromStep;

    @ManyToOne(optional = false)
    private Step toStep;

    @ManyToOne(optional = false)
    private CaseType caseType;

    @Column(nullable = false)
    private int requiredClearance;    // 0 = open to everyone

    //reserved
    public Transition () {}

    //standard
    public Transition(Step fromStep, Step toStep, CaseType caseType, int requiredClearance) {
        this.fromStep = fromStep;
        this.toStep = toStep;
        this.caseType = caseType;
        this.requiredClearance = requiredClearance;
    }

    //for mocks only
    public Transition(Long id, Step fromStep, Step toStep, CaseType caseType, int requiredClearance) {
        this.id = id;
        this.fromStep = fromStep;
        this.toStep = toStep;
        this.caseType = caseType;
        this.requiredClearance = requiredClearance;
    }

    public Long getId() {
        return id;
    }

    public Step getFromStep() {
        return fromStep;
    }

    public Step getToStep() {
        return toStep;
    }

    public CaseType getCaseType() {
        return caseType;
    }

    public int getRequiredClearance() {
        return requiredClearance;
    }

    //check if the given clearance is high enough
    public boolean permits(int clearance) {
        return clearance >= requiredClearance;
    }
}
