package se.tobias.flowdesk.cases.casetype;

public class StepNotFoundException extends RuntimeException {
    private final Long stepId;

    public StepNotFoundException(Long StepId) {
        super("Step with id " + StepId + " not found");
        this.stepId = StepId;
    }

    public Long getStepId() {
        return stepId;
    }
}
