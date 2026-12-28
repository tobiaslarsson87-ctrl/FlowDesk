package se.tobias.flowdesk.cases;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casehandling.CaseNotFoundException;
import se.tobias.flowdesk.cases.casehandling.CaseRepository;
import se.tobias.flowdesk.cases.casehandling.StepNotFoundException;
import se.tobias.flowdesk.cases.casehandling.dto.CaseResponse;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.Step;
import se.tobias.flowdesk.cases.casetype.StepRepository;
import se.tobias.flowdesk.cases.workflow.IllegalTransitionException;
import se.tobias.flowdesk.cases.workflow.Transition;
import se.tobias.flowdesk.cases.workflow.TransitionRepository;
import se.tobias.flowdesk.cases.workflow.TransitionService;
import se.tobias.flowdesk.cases.workflow.event.EventCaseTransitioned;
import java.util.Optional;

//mockito
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransitionServiceTest {

    // --- Mocked dependencies: no database, no Spring ---
    @Mock
    CaseRepository caseRepository;
    @Mock
    StepRepository stepRepository;
    @Mock
    TransitionRepository transitionRepository;
    @Mock
    ApplicationEventPublisher eventPublisher;

    // --- The class under test, with the mocks injected through its constructor ---
    @InjectMocks
    TransitionService transitionService;

    // --- A tiny test workflow: from → to, independent of SampleData ---
    private CaseType caseType;
    private Step fromStep;
    private Step toStep;
    private Case caseEntity;

    @BeforeEach
    void setUp() {
        caseType = new CaseType(1L, "Test type");
        fromStep = new Step(1L, "From", caseType, true);
        toStep = new Step(2L, "To", caseType, false);
        caseEntity = new Case(10L, "Test case", "Description", caseType, fromStep, 0L);
    }

    @Test
    void allowedTransition_movesCaseAndPublishesEvent() {
        // Arrange – mock DB answers
        when(caseRepository.findById(10L)).thenReturn(Optional.of(caseEntity));
        when(stepRepository.findById(2L)).thenReturn(Optional.of(toStep));
        when(transitionRepository.findByFromStepAndToStep(fromStep, toStep))
                .thenReturn(Optional.of(new Transition(1L, fromStep, toStep, caseType, 0)));

        // Act – run transitionService.transition()
        CaseResponse result = transitionService.transition(10L, 2L, 0);

        // Assert - check outcome
        assertEquals("To", result.step());
        assertEquals(toStep, caseEntity.getCurrentStep());
        verify(eventPublisher).publishEvent(any(EventCaseTransitioned.class));
    }

    @Test
    void rejectedTransition_throwsAndLeavesCaseUnchanged() {
        // Arrange – the case and the target step both exist...
        when(caseRepository.findById(10L)).thenReturn(Optional.of(caseEntity));
        when(stepRepository.findById(2L)).thenReturn(Optional.of(toStep));

        // ...but there is no rule allowing From → To
        when(transitionRepository.findByFromStepAndToStep(fromStep, toStep)).thenReturn(Optional.empty());

        // Act/Assert - check outcome and controll that exception is thrown
        assertThrows(IllegalTransitionException.class,
                () -> transitionService.transition(10L, 2L, 0));
        // Side effects
        assertEquals(fromStep, caseEntity.getCurrentStep());   // the case did not move
        verify(eventPublisher, never()).publishEvent(any());   // no history was written
    }

    @Test
    void unknownCase_throwsCaseNotFound() {
        // Arrange – ID 10 is empty in the DB
        when(caseRepository.findById(10L)).thenReturn(Optional.empty());

        // Assert - check that CaseNotFoundException is thrown
        assertThrows(CaseNotFoundException.class,
        () -> transitionService.transition(10L, 2L, 0));

        // Assert – check that nothing was published
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void unknownStep_throwsStepNotFound() {
        // Arrange – ID 1 is empty in the DB
        when(caseRepository.findById(10L)).thenReturn(Optional.of(caseEntity));
        when(stepRepository.findById(2L)).thenReturn(Optional.empty());

        // Assert - check that StepNotFoundException is thrown
        assertThrows(StepNotFoundException.class,
                () -> transitionService.transition(10L, 2L, 0));

        // Assert – check that nothing was published
        verify(eventPublisher, never()).publishEvent(any());
    }
}
