package se.tobias.flowdesk.cases.history;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for /api/v1/cases/{id}/history – the audit trail
class HistoryHttpTest extends HttpTestSupport {

    private static final long UNKNOWN_ID = 999_999L;

    private String historyPath(Long caseId) {
        return CASES + "/" + caseId + "/history";
    }

    @Test
    void newCase_hasCreatedEntry() throws Exception {
        // Create a case → one entry: CREATED, no fromStepName, toStepName "Start"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));

        HttpResponse<String> response = get(historyPath(caseId));

        assertEquals(200, response.statusCode());
        JsonNode entries = json(response);
        assertEquals(1, entries.size());
        assertEquals("CREATED", entries.get(0).get("eventType").asString());
        assertTrue(entries.get(0).get("fromStepName").isNull());
        assertEquals("Start", entries.get(0).get("toStepName").asString());
    }

    @Test
    void transition_addsStepTransitionEntry() throws Exception {
        // Move Start → Middle → two entries, the second is STEP_TRANSITION from "Start" to "Middle"
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        moveCase(caseId, flow.middleStepId());

        HttpResponse<String> response = get(historyPath(caseId));

        assertEquals(200, response.statusCode());
        JsonNode entries = json(response);
        assertEquals(2, entries.size());
        JsonNode transition = entries.get(1);
        assertEquals("STEP_TRANSITION", transition.get("eventType").asString());
        assertEquals("Start", transition.get("fromStepName").asString());
        assertEquals("Middle", transition.get("toStepName").asString());
    }

    @Test
    void rejectedTransition_addsNoEntry() throws Exception {
        // Try Start → End (409) → history still contains only CREATED
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        HttpResponse<String> rejected = moveCase(caseId, flow.endStepId());
        assertEquals(409, rejected.statusCode());

        HttpResponse<String> response = get(historyPath(caseId));

        JsonNode entries = json(response);
        assertEquals(1, entries.size());
        assertEquals("CREATED", entries.get(0).get("eventType").asString());
    }

    @Test
    void history_isOrderedOldestFirst() throws Exception {
        // Several transitions → occurredAt is ascending
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(createCase("Test case", flow.caseTypeId()));
        moveCase(caseId, flow.middleStepId());
        moveCase(caseId, flow.endStepId());

        HttpResponse<String> response = get(historyPath(caseId));

        JsonNode entries = json(response);
        assertEquals(3, entries.size());
        for (int i = 1; i < entries.size(); i++) {
            Instant previous = Instant.parse(entries.get(i - 1).get("occurredAt").asString());
            Instant current = Instant.parse(entries.get(i).get("occurredAt").asString());
            assertFalse(current.isBefore(previous), "History must be ordered oldest first");
        }
    }

    @Test
    void history_withUnknownCase_returns404() throws Exception {
        // Unknown case id → 404
        HttpResponse<String> response = get(historyPath(UNKNOWN_ID));

        assertEquals(404, response.statusCode());
    }
}
