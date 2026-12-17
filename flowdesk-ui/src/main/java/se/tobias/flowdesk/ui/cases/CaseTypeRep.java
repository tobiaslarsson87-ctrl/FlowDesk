package se.tobias.flowdesk.ui.cases;

// representation of a case type, mirrors CaseTypeResponse from case-service
public record CaseTypeRep(Long id, String name) {
}
