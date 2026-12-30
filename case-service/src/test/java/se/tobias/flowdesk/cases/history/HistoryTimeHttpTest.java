package se.tobias.flowdesk.cases.history;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.Step;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for GET /api/v1/history – history per case type, used by analytics-service
class HistoryTimeHttpTest extends HttpTestSupport {

    private static final String HISTORY = "/api/v1/history?caseTypeId=";
    private static final long UNKNOWN_ID = 999_999L;

    @Test
    void historyForCaseType_withSeveralCases_returnsAllRowsOldestFirst() throws Exception {
        // Two cases are created, then the first one is moved → three rows
        TestWorkflow flow = createWorkflow();
        Long first = idOf(createCase("First case", flow.caseTypeId()));
        Long second = idOf(createCase("Second case", flow.caseTypeId()));
        moveCase(first, flow.middleStepId());

        HttpResponse<String> response = get(HISTORY + flow.caseTypeId());

        assertEquals(200, response.statusCode());
        JsonNode rows = json(response);
        assertEquals(3, rows.size());

        // The field names must match HistoryTimeRep in analytics-service
        assertEquals(first, rows.get(0).get("caseId").asLong());
        assertEquals("Start", rows.get(0).get("toStepName").asString());
        assertEquals(second, rows.get(1).get("caseId").asLong());
        assertEquals("Start", rows.get(1).get("toStepName").asString());
        assertEquals(first, rows.get(2).get("caseId").asLong());
        assertEquals("Middle", rows.get(2).get("toStepName").asString());

        Instant created = Instant.parse(rows.get(0).get("occurredAt").asString());
        Instant moved = Instant.parse(rows.get(2).get("occurredAt").asString());
        assertFalse(moved.isBefore(created));
    }

    @Test
    void historyForCaseType_excludesOtherCaseTypes() throws Exception {
        // One case of each type → only the row of the requested type
        TestWorkflow flow = createWorkflow();
        CaseType otherType = caseTypeRepository.save(new CaseType("Other type"));
        stepRepository.save(new Step("Other start", otherType, true));

        Long wanted = idOf(createCase("Wanted case", flow.caseTypeId()));
        createCase("Other case", otherType.getId());

        JsonNode rows = json(get(HISTORY + flow.caseTypeId()));

        assertEquals(1, rows.size());
        assertEquals(wanted, rows.get(0).get("caseId").asLong());
    }

    @Test
    void historyForCaseType_withoutCases_returnsEmptyList() throws Exception {
        // The case type exists but has no cases → empty list, not an error
        TestWorkflow flow = createWorkflow();

        HttpResponse<String> response = get(HISTORY + flow.caseTypeId());

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }

    @Test
    void historyForCaseType_withUnknownCaseType_returns400() throws Exception {
        HttpResponse<String> response = get(HISTORY + UNKNOWN_ID);

        assertEquals(400, response.statusCode());
        assertEquals(UNKNOWN_ID, json(response).get("CaseTypeId").asLong());
    }
}
