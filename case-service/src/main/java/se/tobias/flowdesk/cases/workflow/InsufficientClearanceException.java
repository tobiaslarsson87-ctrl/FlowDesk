package se.tobias.flowdesk.cases.workflow;

public class InsufficientClearanceException extends RuntimeException {
    private final int clearance;
    private final int requiredClearance;

    public InsufficientClearanceException(int clearance, int requiredClearance) {
        super("Clearance " + clearance + " is too low, this transition requires " + requiredClearance);
        this.clearance = clearance;
        this.requiredClearance = requiredClearance;
    }

    public int getClearance() {
        return clearance;
    }

    public int getRequiredClearance() {
        return requiredClearance;
    }
}
