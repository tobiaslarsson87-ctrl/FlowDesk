package se.tobias.flowdesk.analytics.auth;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.analytics.HttpTestSupport;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for the filter chain – is the caller authenticated at all?
class SecurityHttpTest extends HttpTestSupport {

    private static final String STEP_TIMES = "/api/v1/step-times?caseTypeId=1";

    @Test
    void stepTimes_withoutToken_returns401() throws Exception {
        token = null;

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(401, response.statusCode());
        assertNull(receivedQuery);   // case-service was never called
    }

    @Test
    void stepTimes_withTokenSignedByAnotherSecret_returns401() throws Exception {
        // A real JWT with the right claims, but not signed by flowdesk-ui
        token = createToken("another-secret-with-at-least-32-characters");

        HttpResponse<String> response = get(STEP_TIMES);

        assertEquals(401, response.statusCode());
    }

    @Test
    void health_withoutToken_returns200() throws Exception {
        // Must stay open – used by the smoke test in CI
        token = null;

        HttpResponse<String> response = get("/actuator/health");

        assertEquals(200, response.statusCode());
    }
}
