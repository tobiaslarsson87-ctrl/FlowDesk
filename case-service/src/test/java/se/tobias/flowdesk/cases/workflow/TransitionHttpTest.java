package se.tobias.flowdesk.cases.workflow;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for /api/v1/cases/{id}/transitions – the workflow engine through the API
class TransitionHttpTest extends HttpTestSupport {

    private static final long UNKNOWN_ID = 999_999L;

    //Request Bodies

    private String transitionRequestBody(Long toStepId) {
        return """
        {
            "toStepId": %d
        }
        """.formatted(toStepId);
    }

    private String emptyBody() {
        return """
        {
        }
        """;
    }

    private String transitionsPath(Long caseId) {
        return CASES + "/" + caseId + "/transitions";
    }

    //POST /api/v1/cases/{id}/transitions

    @Test
    void moveCase_alongAllowedTransition_returns200AndNewStep() throws Exception {
        // Start → Middle → 200, response shows step "Middle"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = post(transitionsPath(caseId), transitionRequestBody(flow.middleStepId()));

        assertEquals(200, response.statusCode());
        assertEquals("Middle", json(response).get("step").asString());
    }

    @Test
    void moveCase_alongDisallowedTransition_returns409() throws Exception {
        // Start → End (no such transition) → 409 with "FromStep" and "ToStep"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = post(transitionsPath(caseId), transitionRequestBody(flow.endStepId()));

        assertEquals(409, response.statusCode());
        JsonNode body = json(response);
        assertEquals("Start", body.get("FromStep").asString());
        assertEquals("End", body.get("ToStep").asString());
    }

    @Test
    void moveCase_alongDisallowedTransition_leavesCaseUnchanged() throws Exception {
        // After the 409, GET the case → still in "Start"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        post(transitionsPath(caseId), transitionRequestBody(flow.endStepId()));

        HttpResponse<String> response = get(CASES + "/" + caseId);

        assertEquals(200, response.statusCode());
        assertEquals("Start", json(response).get("step").asString());
    }

    @Test
    void moveCase_withUnknownCase_returns404() throws Exception {
        // Unknown case id → 404
        TestWorkflow flow = createWorkflow();

        HttpResponse<String> response = post(transitionsPath(UNKNOWN_ID), transitionRequestBody(flow.middleStepId()));

        assertEquals(404, response.statusCode());
    }

    @Test
    void moveCase_withUnknownStep_returns400() throws Exception {
        // Unknown toStepId → 400 with "StepId"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = post(transitionsPath(caseId), transitionRequestBody(UNKNOWN_ID));

        assertEquals(400, response.statusCode());
        assertEquals(UNKNOWN_ID, json(response).get("StepId").asLong());
    }

    @Test
    void moveCase_withMissingToStepId_returns400() throws Exception {
        // Empty body {} → 400 from validation
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = post(transitionsPath(caseId), emptyBody());

        assertEquals(400, response.statusCode());
    }

    @Test
    void moveCase_throughWholeWorkflow_reachesEnd() throws Exception {
        // Start → Middle → End → final step is "End"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        post(transitionsPath(caseId), transitionRequestBody(flow.middleStepId()));
        HttpResponse<String> response = post(transitionsPath(caseId), transitionRequestBody(flow.endStepId()));

        assertEquals(200, response.statusCode());
        assertEquals("End", json(response).get("step").asString());
    }

    //GET /api/v1/cases/{id}/transitions

    @Test
    void allowedTransitions_fromStart_returnsOnlyMiddle() throws Exception {
        // New case in Start → exactly one option: "Middle"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = get(transitionsPath(caseId));

        assertEquals(200, response.statusCode());
        JsonNode options = json(response);
        assertEquals(1, options.size());
        assertEquals(flow.middleStepId(), options.get(0).get("toStepId").asLong());
        assertEquals("Middle", options.get(0).get("toStepName").asString());
    }

    @Test
    void allowedTransitions_fromEnd_returnsEmptyList() throws Exception {
        // Case moved to End → no further transitions
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        post(transitionsPath(caseId), transitionRequestBody(flow.middleStepId()));
        post(transitionsPath(caseId), transitionRequestBody(flow.endStepId()));

        HttpResponse<String> response = get(transitionsPath(caseId));

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }

    @Test
    void allowedTransitions_withUnknownCase_returns404() throws Exception {
        // Unknown case id → 404
        HttpResponse<String> response = get(transitionsPath(UNKNOWN_ID));

        assertEquals(404, response.statusCode());
    }
}
