package se.tobias.flowdesk.cases.casehandling;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;
import se.tobias.flowdesk.cases.casehandling.dto.CreateCaseRequest;
import se.tobias.flowdesk.cases.casehandling.event.EventCaseCreated;
import se.tobias.flowdesk.cases.casehandling.event.EventCaseDeleted;
import se.tobias.flowdesk.cases.casetype.*;
import se.tobias.flowdesk.cases.workflow.InsufficientClearanceException;

@Service
public class CaseService {
    private final CaseRepository caseRepository;
    private final CaseTypeRepository caseTypeRepository;
    private final StepRepository stepRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final int DELETE_CLEARANCE = 5;

    public CaseService(CaseRepository caseRepository, CaseTypeRepository caseTypeRepository, StepRepository stepRepository, ApplicationEventPublisher eventPublisher) {
        this.caseRepository = caseRepository;
        this.caseTypeRepository = caseTypeRepository;
        this.stepRepository = stepRepository;
        this.eventPublisher = eventPublisher;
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

    @Transactional
    public CaseResponse create(CreateCaseRequest request) {
        CaseType caseType = caseTypeRepository.findById(request.caseTypeId())
                .orElseThrow(() -> new CaseTypeNotFoundException(request.caseTypeId()));

        Step initializedState = stepRepository.findByCaseTypeAndStartStepTrue(caseType)
                .orElseThrow(() -> new IllegalStateException());

        Case entity = new Case(
                request.title(),
                request.description(),
                caseType,
                initializedState
        );

        Case managed = caseRepository.save(entity);

        //notification
        eventPublisher.publishEvent(new EventCaseCreated(managed, initializedState));

        CaseResponse response = CaseResponse.from(managed);

        return response;
    }

    @Transactional
    public void delete(Long id, int clearance) {

        if (clearance < DELETE_CLEARANCE) {
            throw new InsufficientClearanceException(clearance, DELETE_CLEARANCE);
        }

        Case caseEntity = caseRepository.findById(id)
                .orElseThrow(() -> new CaseNotFoundException(id));

        //notification
        eventPublisher.publishEvent(new EventCaseDeleted(caseEntity));

        caseRepository.delete(caseEntity);
    }
}
