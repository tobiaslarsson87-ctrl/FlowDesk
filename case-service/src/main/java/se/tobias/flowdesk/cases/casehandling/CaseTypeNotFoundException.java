package se.tobias.flowdesk.cases.casehandling;

public class CaseTypeNotFoundException extends RuntimeException {
    private final Long caseTypeId;

    public CaseTypeNotFoundException(Long caseTypeId) {
        super("CaseType with id " + caseTypeId + " not found");
        this.caseTypeId = caseTypeId;
    }

    public Long getCaseId() {
        return caseTypeId;
    }
}
