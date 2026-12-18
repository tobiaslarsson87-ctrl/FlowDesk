package se.tobias.flowdesk.cases.casehandling;
import jakarta.persistence.*;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.Step;

@Entity
@Table(name = "cases")
public class Case {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(optional = false)
    private CaseType caseType;

    @ManyToOne(optional = false)
    private Step currentStep;

    @Version
    private Long version;

    //reserved
    public Case() {
    }

    //standard
    public Case(String title, String desc, CaseType caseType, Step currentStep) {
        this.title = title;
        this.description = desc;
        this.caseType = caseType;
        this.currentStep = currentStep;
    }

    //for mocks only
    public Case(Long id, String title, String desc, CaseType caseType, Step currentStep, Long version) {
        this.id = id;
        this.title = title;
        this.description = desc;
        this.caseType = caseType;
        this.currentStep = currentStep;
        this.version = version;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public CaseType getCaseType() {
        return caseType;
    }

    public Step getCurrentStep() {
        return currentStep;
    }

    public Long getVersion() {
        return version;
    }

    // moves the case – the target step must belong to the same case type as the case
    public void moveTo(Step target) {
        if (!target.getCaseType().getId().equals(this.caseType.getId())) {
            throw new IllegalArgumentException("Step does not belong to this case type");
        }
        this.currentStep = target;
    }
}
