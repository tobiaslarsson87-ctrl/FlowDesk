package se.tobias.flowdesk.cases.history.dto;
import se.tobias.flowdesk.cases.casetype.Step;
import se.tobias.flowdesk.cases.history.EventType;
import se.tobias.flowdesk.cases.history.HistoryEntry;

import java.time.Instant;

public record HistoryEntryResponse(
        Long id,
        String caseTitle,
        EventType eventType,
        String fromStepName,
        String toStepName,
        Instant occurredAt
){
    public static HistoryEntryResponse from (HistoryEntry entity) {

        // CREATED entries have no previous step, so transitionFrom is null
        Step from = entity.getTransitionFrom();
        String fromStepName = (from != null) ? from.getName() : null;

        return new HistoryEntryResponse(
                entity.getId(),
                entity.getCaseEntity().getTitle(),
                entity.getEventType(),
                fromStepName,
                entity.getTransitionTo().getName(),
                entity.getOccurredAt()
        );
    }
}
