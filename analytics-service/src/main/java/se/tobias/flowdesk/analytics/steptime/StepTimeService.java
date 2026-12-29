package se.tobias.flowdesk.analytics.steptime;
import org.springframework.stereotype.Service;
import se.tobias.flowdesk.analytics.history.HistoryClient;
import se.tobias.flowdesk.analytics.history.dto.HistoryTimeRep;
import se.tobias.flowdesk.analytics.steptime.dto.StepTimeResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates how long cases stay in each step of their workflow.
 *
 * <p>case-service only knows <em>when</em> a case entered a step. This class turns those
 * points in time into durations, and the durations into one average per step.
 */
@Service
public class StepTimeService {
    private final HistoryClient historyClient;

    public StepTimeService(HistoryClient historyClient) {
        this.historyClient = historyClient;
    }

    /**
     * Calculates the average time per step for all cases of one case type.
     *
     * <ol>
     *   <li>Fetch the history and sort the rows into one list per case.</li>
     *   <li>Measure how long each case stayed in each step.</li>
     *   <li>Calculate one average per step.</li>
     * </ol>
     *
     * <p>Only steps that a case has left are counted. A case that is still in a step has no
     * end time yet, and would make the average too low.
     *
     * @param caseTypeId the case type to calculate for
     * @return one entry per step, or an empty list if no case has left a step yet
     */
    public List<StepTimeResponse> calculateAverageTimePerStep(Long caseTypeId) {
        // Rows from different cases are mixed, but always sorted by time (oldest first).
        List<HistoryTimeRep> rows = historyClient.findByCaseType(caseTypeId);

        // STEP 1: Sort the rows into one list per case.
        // Key = case id, value = all rows of that case.
        // Why: time in a step is the time between two rows of the SAME case. Comparing rows
        // from different cases would give meaningless durations.
        Map<Long, List<HistoryTimeRep>> rowsPerCase = new LinkedHashMap<>();

        for (HistoryTimeRep row : rows) {
            // The first row of a case: there is no list yet, so create an empty one.
            if (!rowsPerCase.containsKey(row.caseId())) {
                rowsPerCase.put(row.caseId(), new ArrayList<>());
            }

            // Add the row to the list of its case. The rows arrive sorted by time, so each
            // list is sorted by time as well.
            List<HistoryTimeRep> caseRows = rowsPerCase.get(row.caseId());
            caseRows.add(row);
        }

        // STEP 2: Measure the time in each step, one case at a time.
        // Key = step name, value = every measured time in that step, from all cases.
        // Why a new key: the average is per STEP, so times from different cases must end up
        // in the same list. Example: "Received" -> [2 h, 4 h, 1 h]
        Map<String, List<Duration>> timesPerStep = new LinkedHashMap<>();

        for (List<HistoryTimeRep> caseRows : rowsPerCase.values()) {
            // Every call adds its times to the same map, so it grows case by case.
            collectStepTimes(caseRows, timesPerStep);
        }

        // STEP 3: Calculate one average per step.
        // Why not until now: all times must be collected first. An average of each case's
        // average would be wrong when a case has visited the same step more than once.
        List<StepTimeResponse> result = new ArrayList<>();

        for (String stepName : timesPerStep.keySet()) {
            List<Duration> times = timesPerStep.get(stepName);

            // Add all times together, starting from zero.
            Duration total = Duration.ZERO;
            for (Duration time : times) {
                total = total.plus(time);
            }

            // Convert through minutes, since toHours() rounds down (90 minutes would become 1 hour).
            // Divided by 60.0 and not 60, otherwise the decimals are lost.
            double totalHours = total.toMinutes() / 60.0;
            double averageHours = totalHours / times.size();

            // The count shows how many measurements the average is based on.
            result.add(new StepTimeResponse(stepName, averageHours, times.size()));


        }

        return result;

    }

    /**
     * Measures how long one case stayed in each step, and adds the times to {@code timesPerStep}.
     *
     * <p>Each row says that the case entered a step. The next row says that it entered another
     * step, and therefore left the first one. The time between them is the time in the first step:
     *
     * <pre>
     * Received         08:00
     * Troubleshooting  10:00   -> 2 h in Received
     * Fixed on site    16:00   -> 6 h in Troubleshooting
     * </pre>
     *
     * <p>The last row has no row after it, so the current step is never measured.
     *
     * @param caseRows     all rows of one case, sorted by time
     * @param timesPerStep the map to add the times to, shared by all cases
     */
    private void collectStepTimes(List<HistoryTimeRep> caseRows, Map<String, List<Duration>> timesPerStep) {
        // Starts at 1, since the row at index 0 has no previous row to compare with.
        // A case with a single row never enters the loop: it has not left any step yet.
        for (int i = 1; i < caseRows.size(); i++) {
            HistoryTimeRep previous = caseRows.get(i - 1);
            HistoryTimeRep current = caseRows.get(i);

            // The time belongs to the PREVIOUS row's step: that is where the case was until now.
            String stepName = previous.toStepName();
            Duration timeInStep = Duration.between(previous.occurredAt(), current.occurredAt());

            // The first time this step appears: there is no list yet, so create an empty one.
            if (!timesPerStep.containsKey(stepName)) {
                timesPerStep.put(stepName, new ArrayList<>());
            }

            timesPerStep.get(stepName).add(timeInStep);
        }
    }
}
