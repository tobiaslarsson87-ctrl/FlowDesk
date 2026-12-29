package se.tobias.flowdesk.analytics.steptime.dto;

// count = number of measurements behind the average
public record StepTimeResponse(String stepName, double averageHours, int count) {
}
