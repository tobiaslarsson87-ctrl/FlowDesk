package se.tobias.flowdesk.cases.workflow.event;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casetype.Step;

public record EventCaseTransitioned(Case caseEntity, Step fromStep, Step toStep) {
}
