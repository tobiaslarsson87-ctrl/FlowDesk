package se.tobias.flowdesk.analytics.history;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.tobias.flowdesk.analytics.history.dto.HistoryTimeRep;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

// Fetches history from case-service
@Component
public class HistoryClient {
    private final RestClient restClient;

    public HistoryClient(@Value("${services.case.url}") String caseServiceUrl) {
        // Timeouts – analytics must not hang if case-service is down
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        RestClient.Builder builder = RestClient.builder();
        builder.baseUrl(caseServiceUrl);
        builder.requestFactory(requestFactory);

        // Runs before every call – forwards the JWT that the caller sent to us
        builder.requestInterceptor((request, body, execution) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Jwt jwt = (Jwt) authentication.getPrincipal();

            request.getHeaders().setBearerAuth(jwt.getTokenValue());
            return execution.execute(request, body);
        });

        this.restClient = builder.build();
    }

    // All cases of one type, sorted by time (rows from different cases are mixed)
    public List<HistoryTimeRep> findByCaseType(Long caseTypeId) {
        List<HistoryTimeRep> response = restClient.get()
                .uri(uri -> uri.path("/api/v1/history")
                        .queryParam("caseTypeId", caseTypeId)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<HistoryTimeRep>>() {});
        return response;
    }
}
