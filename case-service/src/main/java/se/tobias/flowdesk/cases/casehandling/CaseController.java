package se.tobias.flowdesk.cases.casehandling;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;

@RestController
@RequestMapping("/api/v1/cases")
public class CaseController {
    private final CaseService caseService;

    public CaseController(CaseService caseService) {
        this.caseService = caseService;
    }

    @GetMapping
    public PagedModel<CaseResponse> getAll (Pageable pageable) {
        Page<CaseResponse> page = caseService.findAll(pageable);
        return new PagedModel<>(page);
    }

    @GetMapping("/{id}")
    public CaseResponse findById(@PathVariable Long id) {
        return caseService.findById(id);
    }
}
