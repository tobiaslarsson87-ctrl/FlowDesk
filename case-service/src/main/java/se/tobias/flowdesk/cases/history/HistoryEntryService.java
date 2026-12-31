package se.tobias.flowdesk.cases.history;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import se.tobias.flowdesk.cases.casehandling.CaseNotFoundException;
import se.tobias.flowdesk.cases.casehandling.CaseRepository;
import se.tobias.flowdesk.cases.casehandling.event.EventCaseCreated;
import se.tobias.flowdesk.cases.casehandling.event.EventCaseDeleted;
import se.tobias.flowdesk.cases.casetype.CaseTypeNotFoundException;
import se.tobias.flowdesk.cases.casetype.CaseTypeRepository;
import se.tobias.flowdesk.cases.casetype.StepRepository;
import se.tobias.flowdesk.cases.history.dto.HistoryEntryResponse;
import se.tobias.flowdesk.cases.history.dto.HistoryTimeResponse;
import se.tobias.flowdesk.cases.workflow.event.EventCaseTransitioned;
import java.time.Instant;
import java.util.List;

@Service
public class HistoryEntryService {
    private final HistoryEntryRepository historyEntryRepository;
    private final CaseRepository caseRepository;
    private final CaseTypeRepository caseTypeRepository;
    private final StepRepository stepRepository;

    public HistoryEntryService(HistoryEntryRepository historyEntryRepository, CaseRepository caseRepository, CaseTypeRepository caseTypeRepository, StepRepository stepRepository) {
        this.historyEntryRepository = historyEntryRepository;
        this.caseRepository = caseRepository;
        this.caseTypeRepository = caseTypeRepository;
        this.stepRepository = stepRepository;
    }

    public List<HistoryEntryResponse> findHistoryForCaseWithId (Long caseId) {

        //throw 404 if case is non-existent
        if (!caseRepository.existsById(caseId)) {
            throw new CaseNotFoundException(caseId);
        }

        return historyEntryRepository.findAllByCaseEntityIdOrderByOccurredAtAsc(caseId)
                .stream()
                .map(HistoryEntryResponse::from)
                .toList();

    }

    public List<HistoryTimeResponse> findHistoryForCaseTypeWithId (Long caseTypeId) {

        //throw 404 if caseType is non-existent
        if (!caseTypeRepository.existsById(caseTypeId)) {
            throw new CaseTypeNotFoundException(caseTypeId);
        }

        return historyEntryRepository.findAllByCaseEntityCaseTypeIdOrderByOccurredAtAsc(caseTypeId)
                .stream()
                .map(HistoryTimeResponse::from)
                .toList();
    }



    //Listens to CaseService notifications
    @EventListener
    public void onCaseCreated(EventCaseCreated event) {
        HistoryEntry entry = new HistoryEntry(
                event.caseEntity(),
                EventType.CREATED,
                null,
                event.startStep(),
                Instant.now()
        );
        historyEntryRepository.save(entry);
    }

    //Listens to TransitionService notifications
    @EventListener
    public void onCaseMoved(EventCaseTransitioned event) {
        HistoryEntry entry = new HistoryEntry(
                event.caseEntity(),
                EventType.STEP_TRANSITION,
                event.fromStep(),
                event.toStep(),
                Instant.now()
        );
        historyEntryRepository.save(entry);
    }

    //Listens to CaseService notifications
    @EventListener
    public void onCaseDeleted(EventCaseDeleted event) {
        historyEntryRepository.deleteAllByCaseEntityId(event.caseEntity().getId());
    }
}
