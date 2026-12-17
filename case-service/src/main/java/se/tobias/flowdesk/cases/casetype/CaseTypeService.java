package se.tobias.flowdesk.cases.casetype;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.tobias.flowdesk.cases.casetype.dto.CaseTypeResponse;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CaseTypeService {

    private final CaseTypeRepository caseTypeRepository;

    public CaseTypeService(CaseTypeRepository caseTypeRepository) {
        this.caseTypeRepository = caseTypeRepository;
    }

    public List<CaseTypeResponse> findAll() {
        List<CaseType> entities = caseTypeRepository.findAll();
        List<CaseTypeResponse> resources = entities.stream()
                .map(CaseTypeResponse::from)
                .toList();
        return resources;
    }
}
