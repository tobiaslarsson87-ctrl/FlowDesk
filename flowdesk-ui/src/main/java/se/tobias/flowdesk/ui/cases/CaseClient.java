package se.tobias.flowdesk.ui.cases;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CaseClient {
    private final RestClient restClient;

    //builds rest client from yaml path
    public CaseClient(@Value("${services.case.url}") String caseServiceUrl) {
        RestClient.Builder builder = RestClient.builder();
        builder.baseUrl(caseServiceUrl);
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
}
