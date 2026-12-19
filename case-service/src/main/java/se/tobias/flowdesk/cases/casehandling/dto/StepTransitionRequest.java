package se.tobias.flowdesk.cases.casehandling.dto;
import jakarta.validation.constraints.NotNull;

public record StepTransitionRequest(
        @NotNull
        Long toStepId
) {}
