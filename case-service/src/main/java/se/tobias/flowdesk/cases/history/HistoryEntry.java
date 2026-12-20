package se.tobias.flowdesk.cases.history;
import jakarta.persistence.*;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casetype.Step;
import java.time.Instant;

@Entity
public class HistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Case caseEntity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    @ManyToOne
    private Step transitionFrom;

    @ManyToOne
    private Step transitionTo;

    @Column(nullable = false)
    private Instant occurredAt;

    //reserved
    public HistoryEntry (){}

    //standard
    public HistoryEntry(Case caseEntity, EventType eventType, Step transitionFrom, Step transitionTo, Instant occurredAt) {
        this.caseEntity = caseEntity;
        this.eventType = eventType;
        this.transitionFrom = transitionFrom;
        this.transitionTo = transitionTo;
        this.occurredAt = occurredAt;
    }

    //for mocks only
    public HistoryEntry(Long id, Case caseEntity, EventType eventType, Step transitionFrom, Step transitionTo, Instant occurredAt) {
        this.id = id;
        this.caseEntity = caseEntity;
        this.eventType = eventType;
        this.transitionFrom = transitionFrom;
        this.transitionTo = transitionTo;
        this.occurredAt = occurredAt;
    }

    public Long getId() {
        return id;
    }

    public Case getCaseEntity() {
        return caseEntity;
    }

    public EventType getEventType() {
        return eventType;
    }

    public Step getTransitionFrom() {
        return transitionFrom;
    }

    public Step getTransitionTo() {
        return transitionTo;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
