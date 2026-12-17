package se.tobias.flowdesk.cases.casetype;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.cases.casetype.dto.CaseTypeResponse;
import java.util.List;

@RestController
@RequestMapping("/api/v1/case-types")
public class CaseTypeController {

    private final CaseTypeService caseTypeService;

    public CaseTypeController(CaseTypeService caseTypeService) {
        this.caseTypeService = caseTypeService;
    }

    @GetMapping
    public List<CaseTypeResponse> findAll() {
        return caseTypeService.findAll();
    }
}
