package se.tobias.flowdesk.cases.casetype;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for /api/v1/case-types
class CaseTypeHttpTest extends HttpTestSupport {

    private static final String CASE_TYPES = "/api/v1/case-types";

    @Test
    void listCaseTypes_returnsCreatedTypes() throws Exception {
        // createWorkflow() → list contains "Test type" with its id
        TestWorkflow flow = createWorkflow();

        HttpResponse<String> response = get(CASE_TYPES);

        assertEquals(200, response.statusCode());
        JsonNode types = json(response);
        assertEquals(1, types.size());
        assertEquals(flow.caseTypeId(), types.get(0).get("id").asLong());
        assertEquals("Test type", types.get(0).get("name").asString());
    }

    @Test
    void listCaseTypes_withNoTypes_returnsEmptyList() throws Exception {
        // Empty database → 200 with []
        HttpResponse<String> response = get(CASE_TYPES);

        assertEquals(200, response.statusCode());
        assertEquals(0, json(response).size());
    }
}
