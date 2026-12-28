package se.tobias.flowdesk.cases;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import se.tobias.flowdesk.cases.casehandling.CaseRepository;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.CaseTypeRepository;
import se.tobias.flowdesk.cases.casetype.Step;
import se.tobias.flowdesk.cases.casetype.StepRepository;
import se.tobias.flowdesk.cases.history.HistoryEntryRepository;
import se.tobias.flowdesk.cases.workflow.Transition;
import se.tobias.flowdesk.cases.workflow.TransitionRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class HttpTestSupport {
    protected static final ObjectMapper JSON = new ObjectMapper();
    protected static final String CASES = "/api/v1/cases";
    @Value("${flowdesk.jwt.secret}")
    private String jwtSecret;
    protected String token;

    @LocalServerPort
    protected int port;

    protected HttpClient client;

    // Repositories – used to build test data and to clean up after each test
    @Autowired protected CaseTypeRepository caseTypeRepository;
    @Autowired protected StepRepository stepRepository;
    @Autowired protected TransitionRepository transitionRepository;
    @Autowired protected CaseRepository caseRepository;
    @Autowired protected HistoryEntryRepository historyEntryRepository;

    @BeforeEach
    void openClient() {
        token = createToken("tester", 5);
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void cleanUp() {
        client.close();
        // RANDOM_PORT tests are not rolled back – delete in dependency order so every test starts empty
        historyEntryRepository.deleteAll();
        caseRepository.deleteAll();
        transitionRepository.deleteAll();
        stepRepository.deleteAll();
        caseTypeRepository.deleteAll();
    }

    // Same claims as TokenService in flowdesk-ui
    protected String createToken(String username, int clearance) {
        SecretKey key = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();

        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(username)
                .claim("clearance", clearance)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    //Test Data
    // A small workflow of our own: Start → Middle → End (no direct Start → End)
    protected record TestWorkflow(Long caseTypeId, Long startStepId, Long middleStepId, Long endStepId) {}

    protected TestWorkflow createWorkflow() {
        return createWorkflow(0, 0);
    }

    // Same workflow, but each transition requires the given clearance
    protected TestWorkflow createWorkflow(int startToMiddle, int middleToEnd) {
        CaseType type = caseTypeRepository.save(new CaseType("Test type"));
        Step start = stepRepository.save(new Step("Start", type, true));
        Step middle = stepRepository.save(new Step("Middle", type, false));
        Step end = stepRepository.save(new Step("End", type, false));

        transitionRepository.save(new Transition(start, middle, type, startToMiddle));
        transitionRepository.save(new Transition(middle, end, type, middleToEnd));

        return new TestWorkflow(type.getId(), start.getId(), middle.getId(), end.getId());
    }

    //API Helpers
    // POST /api/v1/cases
    protected HttpResponse<String> createCase(String title, Long caseTypeId) throws Exception {
        String body = toJson(Map.of("title", title, "caseTypeId", caseTypeId));
        return post(CASES, body);
    }

    // POST /api/v1/cases/{id}/transitions
    protected HttpResponse<String> moveCase(Long caseId, Long toStepId) throws Exception {
        String body = toJson(Map.of("toStepId", toStepId));
        return post(CASES + "/" + caseId + "/transitions", body);
    }

    // Reads "id" from a JSON response, e.g. the case returned by createCase
    protected Long idOf(HttpResponse<String> response) {
        return json(response).get("id").asLong();
    }

    //Helper Methods
    protected String url(String path) {
        return "http://localhost:" + port + path;
    }

    protected JsonNode json(HttpResponse<String> response) {
        return JSON.readTree(response.body());
    }

    protected String toJson(Object value) {
        return JSON.writeValueAsString(value);
    }

    protected String header(HttpResponse<String> response, String name) {
        return response.headers().firstValue(name).orElse(null);
    }

    private static void applyHeaders(HttpRequest.Builder builder, String... headers) {
        if (headers.length % 2 != 0) {
            throw new IllegalArgumentException("headers must be name/value pairs");
        }
        for (int i = 0; i < headers.length; i += 2) {
            builder.header(headers[i], headers[i + 1]);
        }
    }

    //Request Builders
    // String... takes an optional number of headers – 0, 1 or 100 (e.g. Authorization later)

    //GET
    protected HttpResponse<String> get(String path, String... headers) throws Exception {
        //Complete String for the full URL
        String completeURL = url(path);
        //BUILD URI from it
        URI uri = URI.create(completeURL);
        //Create a builder for a GET request on this URI
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri).GET();
        //Send the token if there is one
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        //Apply headers
        applyHeaders(builder, headers);
        //Build the actual request
        HttpRequest request = builder.build();
        //Send the request and get a String answer
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    //POST
    protected HttpResponse<String> post(String path, String body, String... headers) throws Exception {
        //Complete String for the full URL
        String completeURL = url(path);
        //BUILD URI from it
        URI uri = URI.create(completeURL);
        //Create a builder for a POST request on this URI
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json");
        //Send the token if there is one
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        //Apply headers
        applyHeaders(builder, headers);
        //Build the actual request
        HttpRequest request = builder.build();
        //Send the request and get a String answer
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
