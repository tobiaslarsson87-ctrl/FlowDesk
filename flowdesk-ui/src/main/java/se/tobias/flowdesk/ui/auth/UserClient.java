package se.tobias.flowdesk.ui.auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.tobias.flowdesk.ui.auth.dto.VerifiedUserRep;
import se.tobias.flowdesk.ui.auth.dto.VerifyRep;

import java.net.http.HttpClient;
import java.time.Duration;

//methods here mirror the controllers in user-service
@Component
public class UserClient {
    private final RestClient restClient;

    public UserClient(@Value("${services.user.url}") String userServiceUrl) {
        // Timeouts – login must not hang if user-service is down
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public VerifiedUserRep verify(VerifyRep request) {
        VerifiedUserRep response = restClient.post()
                .uri("/api/v1/auth/verify")
                .body(request)
                .retrieve()
                .body(VerifiedUserRep.class);
        return response;
    }

    public VerifiedUserRep findByUsername(String username) {
        VerifiedUserRep response = restClient.get()
                .uri("/api/v1/users/{username}", username)
                .retrieve()
                .body(VerifiedUserRep.class);
        return response;
    }
}
