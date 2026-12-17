package se.tobias.flowdesk.cases.casehandling.event;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casetype.Step;

public record EventCaseCreated(Case caseEntity, Step startStep) {
}
