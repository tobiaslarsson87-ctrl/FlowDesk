package se.tobias.flowdesk.ui.cases;

//representation of a case, mirrors CaseResponse from case-service
public record CaseRep(
        Long id,
        String title,
        String description,
        String caseType,
        String step
)
{}
