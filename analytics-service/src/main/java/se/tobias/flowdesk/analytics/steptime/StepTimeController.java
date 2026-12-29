package se.tobias.flowdesk.analytics.steptime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.analytics.steptime.dto.StepTimeResponse;

import java.util.List;

@RestController
@RequestMapping("/api/v1/step-times")
public class StepTimeController {
    private final StepTimeService stepTimeService;

    public StepTimeController(StepTimeService stepTimeService) {
        this.stepTimeService = stepTimeService;
    }

    @GetMapping
    public List<StepTimeResponse> getAverageTimePerStep(@RequestParam Long caseTypeId) {
        return stepTimeService.calculateAverageTimePerStep(caseTypeId);
    }
}
