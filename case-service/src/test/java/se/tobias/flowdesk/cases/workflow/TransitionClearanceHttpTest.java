package se.tobias.flowdesk.cases.workflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.tobias.flowdesk.cases.HttpTestSupport;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.Step;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for the clearance rule – who may move a case, and which moves are shown.
// Test data is created with the default token (clearance 5), then the token is replaced.
class TransitionClearanceHttpTest extends HttpTestSupport {

    private String transitionsPath(Long caseId) {
        return CASES + "/" + caseId + "/transitions";
    }

    private int historySize(Long caseId) throws Exception {
        HttpResponse<String> response = get(CASES + "/" + caseId + "/history");
        return json(response).size();
    }

    //POST /api/v1/cases/{id}/transitions

    // Runs once per row: clearance, expected status. Start → Middle requires 2
    @ParameterizedTest
    @CsvSource({"0, 403", "1, 403", "2, 200", "3, 200", "5, 200"})
    void moveCase_withClearance_returnsExpectedStatus(int clearance, int expectedStatus) throws Exception {
        TestWorkflow flow = createWorkflow(2, 4);
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        token = createToken("tester", clearance);
        HttpResponse<String> response = moveCase(caseId, flow.middleStepId());

        assertEquals(expectedStatus, response.statusCode());
    }

    @Test
    void moveCase_withTooLowClearance_returnsClearanceDetails() throws Exception {
        // The 403 explains which level the user has and which level is required
        TestWorkflow flow = createWorkflow(2, 4);
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        token = createToken("tester", 1);
        HttpResponse<String> response = moveCase(caseId, flow.middleStepId());

        assertEquals(403, response.statusCode());
        JsonNode body = json(response);
        assertEquals(1, body.get("Clearance").asInt());
        assertEquals(2, body.get("RequiredClearance").asInt());
    }

    @Test
    void moveCase_withTooLowClearance_leavesCaseAndHistoryUnchanged() throws Exception {
        // After the 403 the case is still in Start, and nothing was added to the history
        TestWorkflow flow = createWorkflow(2, 4);
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        int historyBefore = historySize(caseId);

        token = createToken("tester", 1);
        HttpResponse<String> rejected = moveCase(caseId, flow.middleStepId());
        HttpResponse<String> caseAfter = get(CASES + "/" + caseId);

        assertEquals(403, rejected.statusCode());
        assertEquals("Start", json(caseAfter).get("step").asString());
        assertEquals(historyBefore, historySize(caseId));
    }

    @Test
    void moveCase_secondTransitionRequiresMore_returns403() throws Exception {
        // Clearance 2 is enough for Start → Middle (2) but not for Middle → End (4)
        TestWorkflow flow = createWorkflow(2, 4);
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        token = createToken("tester", 2);
        HttpResponse<String> first = moveCase(caseId, flow.middleStepId());
        HttpResponse<String> second = moveCase(caseId, flow.endStepId());

        assertEquals(200, first.statusCode());
        assertEquals(403, second.statusCode());
    }

    //GET /api/v1/cases/{id}/transitions

    @Test
    void allowedTransitions_withTooLowClearance_returnsEmptyList() throws Exception {
        // Not an error – the user simply has no available moves
        TestWorkflow flow = createWorkflow(2, 4);
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        token = createToken("tester", 1);
        HttpResponse<String> response = get(transitionsPath(caseId));

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }

    @Test
    void allowedTransitions_withMixedRequirements_returnsOnlyPermitted() throws Exception {
        // Two moves from Start: Middle requires 2, End requires 4. Clearance 2 sees only Middle
        TestWorkflow flow = createWorkflow(2, 4);
        CaseType type = caseTypeRepository.findById(flow.caseTypeId()).orElseThrow();
        Step start = stepRepository.findById(flow.startStepId()).orElseThrow();
        Step end = stepRepository.findById(flow.endStepId()).orElseThrow();
        transitionRepository.save(new Transition(start, end, type, 4));
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        token = createToken("tester", 2);
        HttpResponse<String> response = get(transitionsPath(caseId));

        assertEquals(200, response.statusCode());
        JsonNode options = json(response);
        assertEquals(1, options.size());
        assertEquals("Middle", options.get(0).get("toStepName").asString());
    }
}
