package se.tobias.flowdesk.cases.casehandling;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import se.tobias.flowdesk.cases.casehandling.dto.AllowedTransitionResponse;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;
import se.tobias.flowdesk.cases.casehandling.dto.CreateCaseRequest;
import se.tobias.flowdesk.cases.casehandling.dto.StepTransitionRequest;
import se.tobias.flowdesk.cases.history.HistoryEntryService;
import se.tobias.flowdesk.cases.history.dto.HistoryEntryResponse;
import se.tobias.flowdesk.cases.workflow.TransitionService;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cases")
public class CaseController {
    private final CaseService caseService;
    private final HistoryEntryService historyEntryService;
    private final TransitionService transitionService;

    public CaseController(CaseService caseService, HistoryEntryService historyEntryService, TransitionService transitionService) {
        this.caseService = caseService;
        this.historyEntryService = historyEntryService;
        this.transitionService = transitionService;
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

    @GetMapping("/{id}/transitions")
    public List<AllowedTransitionResponse> findAllowedTransitions(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        int clearance = ((Number) jwt.getClaim("clearance")).intValue();
        return transitionService.findAllowed(id, clearance);
    }

    //accidentally removed this last time
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CaseResponse create(@Valid @RequestBody CreateCaseRequest request) {
        return caseService.create(request);
    }

    @PostMapping("/{id}/transitions")
    public CaseResponse transition(
            @PathVariable Long id,
            @Valid @RequestBody StepTransitionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        int clearance = ((Number) jwt.getClaim("clearance")).intValue();
        return transitionService.transition(id, request.toStepId(), clearance);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        int clearance = ((Number) jwt.getClaim("clearance")).intValue();
        caseService.delete(id, clearance);
    }
}
