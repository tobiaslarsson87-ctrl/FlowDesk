package se.tobias.flowdesk.cases.casetype.dto;
import se.tobias.flowdesk.cases.casetype.CaseType;

public record CaseTypeResponse(Long id, String name) {
    public static CaseTypeResponse from(CaseType entity) {
        return new CaseTypeResponse(entity.getId(), entity.getName());
    }
}
