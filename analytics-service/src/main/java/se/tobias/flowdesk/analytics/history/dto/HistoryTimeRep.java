package se.tobias.flowdesk.analytics.history.dto;
import java.time.Instant;

// One row from case-service: the case entered this step at this time
public record HistoryTimeRep(Long caseId, String toStepName, Instant occurredAt) {
}
