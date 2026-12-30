package se.tobias.flowdesk.analytics.steptime;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.analytics.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for GET /api/v1/step-times – the calculation, and the call to case-service
class StepTimeHttpTest extends HttpTestSupport {

    private static final String STEP_TIMES = "/api/v1/step-times?caseTypeId=1";
    private static final double DELTA = 0.001;   // allowed rounding difference for decimals

    // Finds one step in the response, or null if it is missing
    private JsonNode findStep(JsonNode steps, String stepName) {
        for (JsonNode step : steps) {
            if (stepName.equals(step.get("stepName").asString())) {
                return step;
            }
        }
        return null;
    }

    private void assertStep(JsonNode steps, String stepName, double averageHours, int count) {
        JsonNode step = findStep(steps, stepName);
        assertNotNull(step, stepName + " is missing");
        assertEquals(averageHours, step.get("averageHours").asDouble(), DELTA);
        assertEquals(count, step.get("count").asInt());
    }

    //Calculation – normal cases

    @Test
    void stepTimes_withOneFinishedCase_returnsTimeInEveryStep() throws Exception {
        // 2 h in Received, 6 h in Troubleshooting, 20 h in Fixed on site (past midnight)
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T10:00:00Z"),
                historyRow(1, "Fixed on site", "2026-12-01T16:00:00Z"),
                historyRow(1, "Verified", "2026-12-02T12:00:00Z")));

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(200, response.statusCode());
        JsonNode steps = json(response);
        assertEquals(3, steps.size());
        assertStep(steps, "Received", 2.0, 1);
        assertStep(steps, "Troubleshooting", 6.0, 1);
        assertStep(steps, "Fixed on site", 20.0, 1);
    }

    @Test
    void stepTimes_withMixedCases_returnsAveragePerStep() throws Exception {
        // The rows of two cases are mixed: 2 h and 4 h in Received → average 3 h
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(2, "Received", "2026-12-01T09:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T10:00:00Z"),
                historyRow(2, "Troubleshooting", "2026-12-01T13:00:00Z")));

        JsonNode steps = json(get(STEP_TIMES));

        assertStep(steps, "Received", 3.0, 2);
    }

    //Calculation – edge cases

    @Test
    void stepTimes_withOngoingStep_ignoresIt() throws Exception {
        // The case is still in Troubleshooting, so that step has no end time
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T10:00:00Z")));

        JsonNode steps = json(get(STEP_TIMES));

        assertEquals(1, steps.size());
        assertNull(findStep(steps, "Troubleshooting"));
    }

    @Test
    void stepTimes_withOnlyNewCases_returnsEmptyList() throws Exception {
        // Two cases that have not left their first step – the time between them means nothing
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(2, "Received", "2026-12-01T12:00:00Z")));

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }

    @Test
    void stepTimes_withoutHistory_returnsEmptyList() throws Exception {
        caseServiceReturns(200, "[]");

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }

    @Test
    void stepTimes_withReopenedCase_countsEveryVisit() throws Exception {
        // Case 1 is in Troubleshooting twice (2 h and 4 h), case 2 once (9 h).
        // (2 + 4 + 9) / 3 = 5. An average of each case's average would wrongly give 6.
        caseServiceReturns(200, historyBody(
                historyRow(1, "Troubleshooting", "2026-12-01T08:00:00Z"),
                historyRow(2, "Troubleshooting", "2026-12-01T08:00:00Z"),
                historyRow(1, "Fixed on site", "2026-12-01T10:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T12:00:00Z"),
                historyRow(1, "Fixed on site", "2026-12-01T16:00:00Z"),
                historyRow(2, "Fixed on site", "2026-12-01T17:00:00Z")));

        JsonNode steps = json(get(STEP_TIMES));

        assertStep(steps, "Troubleshooting", 5.0, 3);
        assertStep(steps, "Fixed on site", 2.0, 1);
    }

    @Test
    void stepTimes_withPartOfHour_keepsDecimals() throws Exception {
        // 90 minutes → 1.5, not 1
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T09:30:00Z")));

        JsonNode steps = json(get(STEP_TIMES));

        assertStep(steps, "Received", 1.5, 1);
    }

    @Test
    void stepTimes_withStepLeftImmediately_countsZeroHours() throws Exception {
        // 0 h and 4 h → average 2 h. The quick case must still count as a measurement
        caseServiceReturns(200, historyBody(
                historyRow(1, "Received", "2026-12-01T08:00:00Z"),
                historyRow(1, "Troubleshooting", "2026-12-01T08:00:00Z"),
                historyRow(2, "Received", "2026-12-01T09:00:00Z"),
                historyRow(2, "Troubleshooting", "2026-12-01T13:00:00Z")));

        JsonNode steps = json(get(STEP_TIMES));

        assertStep(steps, "Received", 2.0, 2);
    }

    //Call to case-service

    @Test
    void stepTimes_forwardsTokenAndCaseTypeToCaseService() throws Exception {
        get("/api/v1/step-times?caseTypeId=7");

        assertEquals("Bearer " + token, receivedAuthorization);
        assertEquals("caseTypeId=7", receivedQuery);
    }

    @Test
    void stepTimes_withUnknownCaseType_returns400() throws Exception {
        // case-service answers 400 for a case type that does not exist
        caseServiceReturns(400, "{}");

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(400, response.statusCode());
    }

    @Test
    void stepTimes_whenCaseServiceFails_returns503() throws Exception {
        caseServiceReturns(500, "{}");

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(503, response.statusCode());
    }

    //Request validation

    @Test
    void stepTimes_withoutCaseTypeId_returns400() throws Exception {
        HttpResponse<String> response = get("/api/v1/step-times");

        assertEquals(400, response.statusCode());
    }

    @Test
    void stepTimes_withTextAsCaseTypeId_returns400() throws Exception {
        HttpResponse<String> response = get("/api/v1/step-times?caseTypeId=abc");

        assertEquals(400, response.statusCode());
    }
}
