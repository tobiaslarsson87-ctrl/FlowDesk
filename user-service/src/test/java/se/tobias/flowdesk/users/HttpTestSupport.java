package se.tobias.flowdesk.users;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import se.tobias.flowdesk.users.role.UserRole;
import se.tobias.flowdesk.users.role.UserRoleRepository;
import se.tobias.flowdesk.users.user.AppUser;
import se.tobias.flowdesk.users.user.AppUserRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class HttpTestSupport {
    protected static final ObjectMapper JSON = new ObjectMapper();
    protected static final String VERIFY = "/api/v1/auth/verify";
    protected static final String USERS = "/api/v1/users";

    @LocalServerPort
    protected int port;

    protected HttpClient client;

    // Repositories – used to build test data and to clean up after each test
    @Autowired protected UserRoleRepository userRoleRepository;
    @Autowired protected AppUserRepository appUserRepository;
    @Autowired protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void openClient() {
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void cleanUp() {
        client.close();
        // RANDOM_PORT tests are not rolled back – delete in dependency order so every test starts empty
        appUserRepository.deleteAll();
        userRoleRepository.deleteAll();
    }

    //Test Data
    // Saves a role and a user with a BCrypt-hashed password
    protected AppUser createUser(String username, String rawPassword, String roleName, int clearanceLevel) {
        UserRole role = userRoleRepository.save(new UserRole(roleName, clearanceLevel));
        String hash = passwordEncoder.encode(rawPassword);
        return appUserRepository.save(new AppUser(username, hash, role));
    }

    //Helper Methods
    protected String url(String path) {
        return "http://localhost:" + port + path;
    }

    protected JsonNode json(HttpResponse<String> response) {
        return JSON.readTree(response.body());
    }

    //Request Builders
    //GET
    protected HttpResponse<String> get(String path) throws Exception {
        URI uri = URI.create(url(path));
        HttpRequest request = HttpRequest.newBuilder(uri)
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    //POST
    protected HttpResponse<String> post(String path, String body) throws Exception {
        //Complete String for the full URL
        String completeURL = url(path);
        //BUILD URI from it
        URI uri = URI.create(completeURL);
        //Create a builder for a POST request on this URI
        HttpRequest request = HttpRequest.newBuilder(uri)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .build();
        //Send the request and get a String answer
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
