package se.tobias.flowdesk.cases.casehandling;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CaseRepository extends JpaRepository<Case, Long> {
    public Optional<Case> findById (Long id);
}
