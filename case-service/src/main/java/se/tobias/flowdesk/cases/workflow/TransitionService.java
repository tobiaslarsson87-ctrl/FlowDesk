package se.tobias.flowdesk.cases.workflow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casehandling.CaseNotFoundException;
import se.tobias.flowdesk.cases.casehandling.CaseRepository;
import se.tobias.flowdesk.cases.casehandling.StepNotFoundException;
import se.tobias.flowdesk.cases.casehandling.dto.AllowedTransitionResponse;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;
import se.tobias.flowdesk.cases.casetype.Step;
import se.tobias.flowdesk.cases.casetype.StepRepository;
import se.tobias.flowdesk.cases.workflow.event.EventCaseTransitioned;

import java.util.List;

@Service
public class TransitionService {
    private final TransitionRepository transitionRepository;
    private final CaseRepository caseRepository;
    private final StepRepository stepRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransitionService(TransitionRepository transitionRepository, CaseRepository caseRepository, StepRepository stepRepository, ApplicationEventPublisher eventPublisher) {
        this.transitionRepository = transitionRepository;
        this.caseRepository = caseRepository;
        this.stepRepository = stepRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<AllowedTransitionResponse> findAllowed (Long caseId) {
        Case caseEntity = caseRepository.findById(caseId)
                .orElseThrow(() -> new CaseNotFoundException(caseId));

        List<Transition> transitions = transitionRepository.findAllByFromStep(caseEntity.getCurrentStep());

        return transitions.stream()
                .map(AllowedTransitionResponse::from)
                .toList();
    }

    @Transactional
    public CaseResponse transition (Long caseId, Long toStepId) {
        Case caseEntity = caseRepository.findById(caseId)
                .orElseThrow(() -> new CaseNotFoundException(caseId));

        Step fromStep = caseEntity.getCurrentStep();
        Step toStep = stepRepository.findById(toStepId)
                .orElseThrow(() -> new StepNotFoundException(toStepId));

        transitionRepository.findByFromStepAndToStep(fromStep, toStep)
                .orElseThrow(() -> new IllegalTransitionException(fromStep.getName(), toStep.getName()));

        caseEntity.moveTo(toStep);

        eventPublisher.publishEvent(new EventCaseTransitioned(caseEntity, fromStep , toStep));

        return CaseResponse.from(caseEntity);
    }
}
