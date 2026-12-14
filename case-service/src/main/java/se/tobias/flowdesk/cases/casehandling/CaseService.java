package se.tobias.flowdesk.cases.casehandling;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;

@Service
public class CaseService {
    private final CaseRepository caseRepository;

    public CaseService(CaseRepository caseRepository) {
        this.caseRepository = caseRepository;
    }

    public Page<CaseResponse> findAll(Pageable pageable) {
        Page<Case> entity = caseRepository.findAll(pageable);
        Page<CaseResponse> resource = entity.map(CaseResponse::from);
        return resource;
    }

    public CaseResponse findById(Long id) {
        Case entity = caseRepository.findById(id)
                .orElseThrow(() -> new CaseNotFoundException(id));

        return CaseResponse.from(entity);
    }
}
