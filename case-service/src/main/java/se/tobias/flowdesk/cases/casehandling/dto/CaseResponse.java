package se.tobias.flowdesk.cases.casehandling.dto;
import se.tobias.flowdesk.cases.casehandling.Case;

public record CaseResponse(
        Long id,
        String title,
        String description,
        String caseType,
        String step,
        Long version
)
{
    public static CaseResponse from (Case entity) {
        return new CaseResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCaseType().getName(),
                entity.getCurrentStep().getName(),
                entity.getVersion()
        );
    }
}
