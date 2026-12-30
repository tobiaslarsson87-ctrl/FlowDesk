package se.tobias.flowdesk.analytics;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

// Every call in these tests is a real HTTP call. case-service is replaced by a small
// server that runs inside the test and answers with whatever the test has chosen.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class HttpTestSupport {
    protected static final ObjectMapper JSON = new ObjectMapper();

    //Fake case-service
    // What it answers – chosen by each test
    private static volatile int responseStatus;
    private static volatile String responseBody;
    // What it received – checked by the tests
    protected static volatile String receivedAuthorization;
    protected static volatile String receivedQuery;

    private static final HttpServer CASE_SERVICE = startFakeCaseService();

    @Value("${flowdesk.jwt.secret}")
    private String jwtSecret;

    // Sent with every request. A test can replace it, or set it to null to send no token.
    protected String token;

    @LocalServerPort
    protected int port;

    protected HttpClient client;

    private static HttpServer startFakeCaseService() {
        try {
            // Port 0 = any free port
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);

            server.createContext("/api/v1/history", exchange -> {
                receivedAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
                receivedQuery = exchange.getRequestURI().getQuery();

                byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(responseStatus, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });

            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Replaces the address in application.yaml, so HistoryClient calls the fake server
    @DynamicPropertySource
    static void useFakeCaseService(DynamicPropertyRegistry registry) {
        registry.add("services.case.url", () -> "http://localhost:" + CASE_SERVICE.getAddress().getPort());
    }

    @BeforeEach
    void setUp() {
        token = createToken(jwtSecret);
        client = HttpClient.newHttpClient();

        // Every test starts with an empty history and nothing received
        caseServiceReturns(200, "[]");
        receivedAuthorization = null;
        receivedQuery = null;
    }

    @AfterEach
    void closeClient() {
        client.close();
    }

    //Test Data
    protected void caseServiceReturns(int status, String body) {
        responseStatus = status;
        responseBody = body;
    }

    // One history row: the case entered this step at this time
    protected String historyRow(long caseId, String stepName, String occurredAt) {
        return """
                {
                  "caseId": %d,
                  "toStepName": "%s",
                  "occurredAt": "%s"
                }
                """.formatted(caseId, stepName, occurredAt);
    }

    // Rows must be given oldest first, the way case-service sorts them
    protected String historyBody(String... rows) {
        return "[" + String.join(",", rows) + "]";
    }

    // Same claims as TokenService in flowdesk-ui
    protected String createToken(String secret) {
        SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtEncoder encoder = NimbusJwtEncoder.withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();

        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("tester")
                .claim("clearance", 5)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    //Helper Methods
    protected JsonNode json(HttpResponse<String> response) {
        return JSON.readTree(response.body());
    }

    //GET
    protected HttpResponse<String> get(String path) throws Exception {
        URI uri = URI.create("http://localhost:" + port + path);
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri).GET();
        //Send the token if there is one
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        HttpRequest request = builder.build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
