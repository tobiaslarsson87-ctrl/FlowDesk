package se.tobias.flowdesk.users.auth;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.users.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for POST /api/v1/auth/verify
class VerifyHttpTest extends HttpTestSupport {

    @Test
    void verify_withValidCredentials_returnsUserRoleAndClearance() throws Exception {
        // Correct username and password → 200 with username, role name and clearance level
        createUser("technician", "secret", "Technician", 2);

        HttpResponse<String> response = post(VERIFY, verifyRequestBody("technician", "secret"));

        assertEquals(200, response.statusCode());
        JsonNode body = json(response);
        assertEquals("technician", body.get("username").asString());
        assertEquals("Technician", body.get("roleName").asString());
        assertEquals(2, body.get("clearanceLevel").asInt());
    }

    @Test
    void verify_withValidCredentials_neverReturnsPassword() throws Exception {
        // The hash must never leave the service
        createUser("technician", "secret", "Technician", 2);

        HttpResponse<String> response = post(VERIFY, verifyRequestBody("technician", "secret"));

        assertEquals(200, response.statusCode());
        assertFalse(json(response).has("password"));
    }

    @Test
    void verify_withWrongPassword_returns401() throws Exception {
        createUser("technician", "secret", "Technician", 2);

        HttpResponse<String> response = post(VERIFY, verifyRequestBody("technician", "wrong"));

        assertEquals(401, response.statusCode());
    }

    @Test
    void verify_withUnknownUser_returns401() throws Exception {
        HttpResponse<String> response = post(VERIFY, verifyRequestBody("nobody", "secret"));

        assertEquals(401, response.statusCode());
    }

    @Test
    void verify_unknownUserAndWrongPassword_giveSameAnswer() throws Exception {
        // Same detail text for both – the response must not reveal which usernames exist
        createUser("technician", "secret", "Technician", 2);

        HttpResponse<String> wrongPassword = post(VERIFY, verifyRequestBody("technician", "wrong"));
        HttpResponse<String> unknownUser = post(VERIFY, verifyRequestBody("nobody", "secret"));

        assertEquals(json(wrongPassword).get("detail").asString(), json(unknownUser).get("detail").asString());
    }

    @Test
    void verify_withBlankUsername_returns400() throws Exception {
        // Requires @Valid on the @RequestBody in VerifyController
        HttpResponse<String> response = post(VERIFY, verifyRequestBody("", "secret"));

        assertEquals(400, response.statusCode());
    }

    //Request Bodies
    private String verifyRequestBody(String username, String password) {
        return """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);
    }
}
