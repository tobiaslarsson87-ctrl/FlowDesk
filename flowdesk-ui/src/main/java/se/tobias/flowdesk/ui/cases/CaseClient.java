package se.tobias.flowdesk.ui.cases;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.tobias.flowdesk.ui.auth.JwtInterceptor;
import se.tobias.flowdesk.ui.cases.dto.*;

import java.util.List;

//methods here mirrors methods from case-service controllers
@Component
public class CaseClient {
    private final RestClient restClient;

    //builds rest client for correct path, defined in application.yaml
    public CaseClient(@Value("${services.case.url}") String caseServiceUrl, JwtInterceptor jwtInterceptor) {
        RestClient.Builder builder = RestClient.builder();
        builder.baseUrl(caseServiceUrl);

        builder.requestInterceptor(jwtInterceptor);

        this.restClient = builder.build();
    }

    public PageRep findAll(int page, int size) {
        PageRep response = restClient.get()
                .uri(uri -> uri.path("/api/v1/cases")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .body(PageRep.class);
        return response;
    }

    public List<CaseTypeRep> findAllCaseTypes() {
        List<CaseTypeRep> response = restClient.get()
                .uri("/api/v1/case-types")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CaseTypeRep>>() {});
        return response;
    }

    public List<AllowedTransitionRep> findAllowedTransitions(Long caseId) {
        List<AllowedTransitionRep> response = restClient.get()
                .uri("/api/v1/cases/{id}/transitions", caseId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<AllowedTransitionRep>>() {});
        return response;
    }

    public List<HistoryEntryRep> findHistory(Long caseId) {
        List<HistoryEntryRep> response = restClient.get()
                .uri("/api/v1/cases/{id}/history", caseId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<HistoryEntryRep>>() {});
        return response;
    }

    public CaseRep create(CreateCaseRep request) {
        CaseRep response = restClient.post()
                .uri("/api/v1/cases")
                .body(request)
                .retrieve()
                .body(CaseRep.class);
        return response;
    }

    public CaseRep transition(Long caseId, Long toStepId) {
        CaseRep response = restClient.post()
                .uri("/api/v1/cases/{id}/transitions", caseId)
                .body(new StepTransitionRep(toStepId))
                .retrieve()
                .body(CaseRep.class);
        return response;
    }

    // Answers 204 without a body, so there is nothing to return
    public void delete(Long caseId) {
        restClient.delete()
                .uri("/api/v1/cases/{id}", caseId)
                .retrieve()
                .toBodilessEntity();
    }
}
