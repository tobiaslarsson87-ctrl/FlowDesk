package se.tobias.flowdesk.cases.casehandling.dto;
import se.tobias.flowdesk.cases.workflow.Transition;

public record AllowedTransitionResponse(Long toStepId, String toStepName) {
    public static AllowedTransitionResponse from (Transition transition) {
        return new AllowedTransitionResponse(
                transition.getToStep().getId(),
                transition.getToStep().getName()
        );
    }
}
