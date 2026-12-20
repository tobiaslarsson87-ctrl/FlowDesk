package se.tobias.flowdesk.cases.workflow;

public class IllegalTransitionException extends RuntimeException {
    private final String fromStepName;
    private final String toStepName;

    public IllegalTransitionException(String fromStepName, String toStepName) {
        super("Transition from " + fromStepName + " to " + toStepName + " is not allowed");
        this.fromStepName = fromStepName;
        this.toStepName = toStepName;
    }

    public String getFromStepName() {
        return fromStepName;
    }

    public String getToStepName() {
        return toStepName;
    }
}
