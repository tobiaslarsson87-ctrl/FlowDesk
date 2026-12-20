package se.tobias.flowdesk.ui.cases.dto;

// payload for creating a case, mirrors CreateCaseRequest in case-service
public record CreateCaseRep(String title, String description, Long caseTypeId) {}
