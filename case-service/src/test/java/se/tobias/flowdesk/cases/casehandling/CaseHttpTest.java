package se.tobias.flowdesk.cases.casehandling;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for /api/v1/cases – creating and reading cases
class CaseHttpTest extends HttpTestSupport {

    private static final long UNKNOWN_ID = 999_999L;

    //Request Bodies

    private String caseRequestBody(Long caseTypeId) {
        return """
        {
            "title": "Mast 877 loses signal",
            "description": "Signal dropped after the storm",
            "caseTypeId": %d
        }
        """.formatted(caseTypeId);
    }

    private String blankTitleBody(Long caseTypeId) {
        return """
        {
            "title": "   ",
            "caseTypeId": %d
        }
        """.formatted(caseTypeId);
    }

    //POST /api/v1/cases

    @Test
    void createCase_returns201AndCaseInStartStep() throws Exception {
        // Valid request → 201, response contains id, title and the workflow's start step
        TestWorkflow flow = createWorkflow();

        HttpResponse<String> response = post(CASES, caseRequestBody(flow.caseTypeId()));

        assertEquals(201, response.statusCode());
        JsonNode body = json(response);
        assertTrue(body.get("id").asLong() > 0);
        assertEquals("Mast 877 loses signal", body.get("title").asString());
        assertEquals("Start", body.get("step").asString());
    }

    @Test
    void createCase_withBlankTitle_returns400() throws Exception {
        // Title with only whitespace → 400 from validation
        TestWorkflow flow = createWorkflow();

        HttpResponse<String> response = post(CASES, blankTitleBody(flow.caseTypeId()));

        assertEquals(400, response.statusCode());
    }

    @Test
    void createCase_withUnknownCaseType_returns400() throws Exception {
        // caseTypeId that doesn't exist → 400 with "CaseTypeId" in the problem detail
        HttpResponse<String> response = post(CASES, caseRequestBody(UNKNOWN_ID));

        assertEquals(400, response.statusCode());
        assertEquals(UNKNOWN_ID, json(response).get("CaseTypeId").asLong());
    }

    //GET /api/v1/cases

    @Test
    void listCases_returnsPageWithCreatedCases() throws Exception {
        // Create two cases → content has two items and page.totalElements is 2
        TestWorkflow flow = createWorkflow();
        post(CASES, caseRequestBody(flow.caseTypeId()));
        post(CASES, caseRequestBody(flow.caseTypeId()));

        HttpResponse<String> response = get(CASES);

        assertEquals(200, response.statusCode());
        JsonNode body = json(response);
        assertEquals(2, body.get("content").size());
        assertEquals(2, body.get("page").get("totalElements").asLong());
    }

    @Test
    void listCases_respectsPageSize() throws Exception {
        // Create three cases, request size=2 → content has two items, totalPages is 2
        TestWorkflow flow = createWorkflow();
        post(CASES, caseRequestBody(flow.caseTypeId()));
        post(CASES, caseRequestBody(flow.caseTypeId()));
        post(CASES, caseRequestBody(flow.caseTypeId()));

        HttpResponse<String> response = get(CASES + "?page=0&size=2");

        assertEquals(200, response.statusCode());
        JsonNode body = json(response);
        assertEquals(2, body.get("content").size());
        assertEquals(2, body.get("page").get("totalPages").asInt());
    }

    //GET /api/v1/cases/{id}

    @Test
    void getCase_returnsCase() throws Exception {
        // Existing id → 200 with the same title, case type and step
        TestWorkflow flow = createWorkflow();
        Long caseId = idOf(post(CASES, caseRequestBody(flow.caseTypeId())));

        HttpResponse<String> response = get(CASES + "/" + caseId);

        assertEquals(200, response.statusCode());
        JsonNode body = json(response);
        assertEquals("Mast 877 loses signal", body.get("title").asString());
        assertEquals("Test type", body.get("caseType").asString());
        assertEquals("Start", body.get("step").asString());
    }

    @Test
    void getCase_withUnknownId_returns404() throws Exception {
        // Unknown id → 404 with "CaseId" in the problem detail
        HttpResponse<String> response = get(CASES + "/" + UNKNOWN_ID);

        assertEquals(404, response.statusCode());
        assertEquals(UNKNOWN_ID, json(response).get("CaseId").asLong());
    }
}
