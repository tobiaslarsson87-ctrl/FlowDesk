package se.tobias.flowdesk.cases.casetype;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StepRepository extends JpaRepository<Step, Long> {
    Optional<Step> findByCaseTypeAndStartStepTrue(CaseType caseType);
}
