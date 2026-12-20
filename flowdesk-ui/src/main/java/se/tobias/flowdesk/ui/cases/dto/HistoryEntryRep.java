package se.tobias.flowdesk.ui.cases.dto;
import java.time.Instant;

public record HistoryEntryRep(
        Long id,
        String caseTitle,
        String eventType,
        String fromStepName,
        String toStepName,
        Instant occurredAt
) {}
