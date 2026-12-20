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

    //reserved
    public Transition () {}

    //standard
    public Transition(Step fromStep, Step toStep, CaseType caseType) {
        this.fromStep = fromStep;
        this.toStep = toStep;
        this.caseType = caseType;
    }

    //for mocks only
    public Transition(Long id, Step fromStep, Step toStep, CaseType caseType) {
        this.id = id;
        this.fromStep = fromStep;
        this.toStep = toStep;
        this.caseType = caseType;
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
}
