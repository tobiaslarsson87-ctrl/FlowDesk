package se.tobias.flowdesk.cases.casehandling;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;
import se.tobias.flowdesk.cases.casehandling.dto.CreateCaseRequest;
import se.tobias.flowdesk.cases.history.HistoryEntryService;
import se.tobias.flowdesk.cases.history.dto.HistoryEntryResponse;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cases")
public class CaseController {
    private final CaseService caseService;
    private final HistoryEntryService historyEntryService;

    public CaseController(CaseService caseService, HistoryEntryService historyEntryService) {
        this.caseService = caseService;
        this.historyEntryService = historyEntryService;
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

    @GetMapping("/{id}/history")
    public List<HistoryEntryResponse> showHistory(@PathVariable Long id) {
        return historyEntryService.findHistoryForCaseWithId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CaseResponse create(@Valid @RequestBody CreateCaseRequest request) {
        return caseService.create(request);
    }
}
