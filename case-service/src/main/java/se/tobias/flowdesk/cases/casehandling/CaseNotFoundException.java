package se.tobias.flowdesk.cases.casehandling;

public class CaseNotFoundException extends RuntimeException {

    private final Long caseId;

    public CaseNotFoundException(Long caseId) {
        super("Case with id " + caseId + " not found");
        this.caseId = caseId;
    }

    public Long getCaseId() {
        return caseId;
    }
}
