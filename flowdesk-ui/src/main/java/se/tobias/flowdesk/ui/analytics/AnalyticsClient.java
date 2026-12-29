package se.tobias.flowdesk.ui.analytics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.tobias.flowdesk.ui.analytics.dto.StepTimeRep;
import se.tobias.flowdesk.ui.auth.JwtInterceptor;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

//methods here mirror the controllers in analytics-service
@Component
public class AnalyticsClient {
    private final RestClient restClient;

    public AnalyticsClient(@Value("${services.analytics.url}") String analyticsServiceUrl, JwtInterceptor jwtInterceptor) {
        // Longer read timeout than in analytics-service, which in turn waits for case-service
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        RestClient.Builder builder = RestClient.builder();
        builder.baseUrl(analyticsServiceUrl);
        builder.requestFactory(requestFactory);
        builder.requestInterceptor(jwtInterceptor);
        this.restClient = builder.build();
    }

    public List<StepTimeRep> findStepTimes(Long caseTypeId) {
        List<StepTimeRep> response = restClient.get()
                .uri(uri -> uri.path("/api/v1/step-times")
                        .queryParam("caseTypeId", caseTypeId)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<StepTimeRep>>() {});
        return response;
    }
}
