package se.tobias.flowdesk.users.user;

import org.junit.jupiter.api.Test;
import se.tobias.flowdesk.users.HttpTestSupport;
import tools.jackson.databind.JsonNode;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

// HTTP tests for GET /api/v1/users/{username}
class AppUserHttpTest extends HttpTestSupport {

    @Test
    void findByUsername_withExistingUser_returnsRoleAndClearance() throws Exception {
        createUser("technician", "secret", "Technician", 2);

        HttpResponse<String> response = get(USERS + "/technician");

        assertEquals(200, response.statusCode());
        JsonNode body = json(response);
        assertEquals("technician", body.get("username").asString());
        assertEquals("Technician", body.get("roleName").asString());
        assertEquals(2, body.get("clearanceLevel").asInt());
        assertFalse(body.has("password"));
    }

    @Test
    void findByUsername_withUnknownUser_returns404() throws Exception {
        HttpResponse<String> response = get(USERS + "/nobody");

        assertEquals(404, response.statusCode());
    }
}
