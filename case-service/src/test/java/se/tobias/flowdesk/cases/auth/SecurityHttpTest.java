package se.tobias.flowdesk.cases.auth;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.cases.HttpTestSupport;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for the filter chain – is the caller authenticated at all?
class SecurityHttpTest extends HttpTestSupport {

    @Test
    void findAll_withoutToken_returns401() throws Exception {
        token = null;

        HttpResponse<String> response = get(CASES);

        assertEquals(401, response.statusCode());
    }

    @Test
    void findAll_withInvalidToken_returns401() throws Exception {
        // Not signed with our secret
        token = "not-a-real-token";

        HttpResponse<String> response = get(CASES);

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
