package se.tobias.flowdesk.cases.history.dto;
import se.tobias.flowdesk.cases.history.HistoryEntry;
import java.time.Instant;

// Slim history row for calculations, used by analytics-service
public record HistoryTimeResponse(Long caseId, String toStepName, Instant occurredAt) {
    public static HistoryTimeResponse from(HistoryEntry entity) {
        return new HistoryTimeResponse(
                entity.getCaseEntity().getId(),
                entity.getTransitionTo().getName(),
                entity.getOccurredAt()
        );
    }
}
