package se.tobias.flowdesk.cases.common;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.tobias.flowdesk.cases.casehandling.Case;
import se.tobias.flowdesk.cases.casehandling.CaseRepository;
import se.tobias.flowdesk.cases.casetype.CaseType;
import se.tobias.flowdesk.cases.casetype.CaseTypeRepository;
import se.tobias.flowdesk.cases.casetype.Step;
import se.tobias.flowdesk.cases.casetype.StepRepository;
import se.tobias.flowdesk.cases.workflow.Transition;
import se.tobias.flowdesk.cases.workflow.TransitionRepository;

@Component
@Profile("!test")   // HTTP tests create their own data
public class SampleData implements ApplicationRunner {
    private final CaseTypeRepository caseTypeRepository;
    private final StepRepository stepRepository;
    private final CaseRepository caseRepository;
    private final TransitionRepository transitionRepository;

    public SampleData(CaseTypeRepository caseTypeRepository,
                      StepRepository stepRepository,
                      CaseRepository caseRepository,
                      TransitionRepository transitionRepository) {
        this.caseTypeRepository = caseTypeRepository;
        this.stepRepository = stepRepository;
        this.caseRepository = caseRepository;
        this.transitionRepository = transitionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Seed only once – keeps existing data in MySQL between restarts
        if (caseTypeRepository.count() > 0) {
            return;
        }

        CaseType mastFault = caseTypeRepository.save(new CaseType("Mast fault"));

        Step received        = stepRepository.save(new Step("Received", mastFault, true));
        Step troubleshooting = stepRepository.save(new Step("Troubleshooting", mastFault, false));
        Step waitingForPart  = stepRepository.save(new Step("Waiting for part", mastFault, false));
        Step fixedOnSite     = stepRepository.save(new Step("Fixed on site", mastFault, false));
        Step verified        = stepRepository.save(new Step("Verified", mastFault, false));

        // Allowed transitions in the mast fault workflow
        transitionRepository.save(new Transition(received,        troubleshooting, mastFault, 2));
        transitionRepository.save(new Transition(troubleshooting, waitingForPart,  mastFault, 2));
        transitionRepository.save(new Transition(troubleshooting, fixedOnSite,     mastFault, 2));
        transitionRepository.save(new Transition(waitingForPart,  fixedOnSite,     mastFault, 2));
        transitionRepository.save(new Transition(fixedOnSite,     verified,        mastFault, 4));
        transitionRepository.save(new Transition(fixedOnSite,     troubleshooting, mastFault, 4)); // reopen if the fix didn't hold

        caseRepository.save(new Case("Mast 877 loses signal",
                "Signal dropped after last night's storm", mastFault, troubleshooting));
        caseRepository.save(new Case("Mast 312 power failure",
                "No power since 06:00", mastFault, received));
        caseRepository.save(new Case("Mast 554 damaged antenna",
                "Antenna bent, replacement ordered", mastFault, waitingForPart));
    }
}
