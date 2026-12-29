package se.tobias.flowdesk.cases.history;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.cases.history.dto.HistoryTimeResponse;
import java.util.List;

@RestController
@RequestMapping("/api/v1/history")
public class HistoryController {
    private final HistoryEntryService historyEntryService;

    public HistoryController(HistoryEntryService historyEntryService) {
        this.historyEntryService = historyEntryService;
    }

    @GetMapping
    public List<HistoryTimeResponse> getHistoryTime (@RequestParam Long caseTypeId) {
        return historyEntryService.findHistoryForCaseTypeWithId(caseTypeId);
    }
}
