package se.tobias.flowdesk.cases.workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import se.tobias.flowdesk.cases.casetype.Step;
import java.util.List;
import java.util.Optional;

public interface TransitionRepository extends JpaRepository<Transition, Long> {
    Optional<Transition> findByFromStepAndToStep(Step fromStep, Step toStep);
    List<Transition> findAllByFromStep(Step fromStep);
}
