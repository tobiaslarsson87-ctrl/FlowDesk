package se.tobias.flowdesk.cases.history;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoryEntryRepository extends JpaRepository<HistoryEntry, Long> {
    List<HistoryEntry> findAllByCaseEntityIdOrderByOccurredAtAsc(Long caseId);
    List<HistoryEntry> findAllByCaseEntityCaseTypeIdOrderByOccurredAtAsc (Long id);
    void deleteAllByCaseEntityId(Long caseId);
}
