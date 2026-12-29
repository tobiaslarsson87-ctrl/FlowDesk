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
import se.tobias.flowdesk.cases.history.EventType;
import se.tobias.flowdesk.cases.history.HistoryEntry;
import se.tobias.flowdesk.cases.history.HistoryEntryRepository;
import se.tobias.flowdesk.cases.workflow.Transition;
import se.tobias.flowdesk.cases.workflow.TransitionRepository;

import java.time.Duration;
import java.time.Instant;

@Component
@Profile("!test")   // HTTP tests create their own data
public class SampleData implements ApplicationRunner {
    private final CaseTypeRepository caseTypeRepository;
    private final StepRepository stepRepository;
    private final CaseRepository caseRepository;
    private final TransitionRepository transitionRepository;
    private final HistoryEntryRepository historyEntryRepository;

    public SampleData(CaseTypeRepository caseTypeRepository,
                      StepRepository stepRepository,
                      CaseRepository caseRepository,
                      TransitionRepository transitionRepository,
                      HistoryEntryRepository historyEntryRepository) {
        this.caseTypeRepository = caseTypeRepository;
        this.stepRepository = stepRepository;
        this.caseRepository = caseRepository;
        this.transitionRepository = transitionRepository;
        this.historyEntryRepository = historyEntryRepository;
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

        // Finished cases – the hours are chosen so the average time per step is easy to check:
        // Received 3, Troubleshooting 8, Waiting for part 96, Fixed on site 20
        seedCase("Mast 204 weak signal", "Antenna out of alignment", received, Duration.ofDays(40),
                new SeedMove(troubleshooting, 2),
                new SeedMove(fixedOnSite, 6),
                new SeedMove(verified, 20));
        seedCase("Mast 118 no signal", "Broken amplifier", received, Duration.ofDays(35),
                new SeedMove(troubleshooting, 4),
                new SeedMove(waitingForPart, 8),
                new SeedMove(fixedOnSite, 72),
                new SeedMove(verified, 24));
        seedCase("Mast 431 loose cable", "Cable came loose in strong wind", received, Duration.ofDays(28),
                new SeedMove(troubleshooting, 1),
                new SeedMove(fixedOnSite, 5),
                new SeedMove(verified, 16));
        seedCase("Mast 620 cooling failure", "Fan stopped, cabinet overheating", received, Duration.ofDays(21),
                new SeedMove(troubleshooting, 3),
                new SeedMove(waitingForPart, 10),
                new SeedMove(fixedOnSite, 96),
                new SeedMove(verified, 30));
        seedCase("Mast 209 blown fuse", "Fuse blown after a power surge", received, Duration.ofDays(14),
                new SeedMove(troubleshooting, 2),
                new SeedMove(fixedOnSite, 4),
                new SeedMove(verified, 12));
        seedCase("Mast 745 lightning damage", "Radio unit hit by lightning", received, Duration.ofDays(10),
                new SeedMove(troubleshooting, 6),
                new SeedMove(waitingForPart, 15),
                new SeedMove(fixedOnSite, 120),
                new SeedMove(verified, 18));

        // Ongoing cases – the current step has no end time yet
        seedCase("Mast 877 loses signal", "Signal dropped after last night's storm", received, Duration.ofHours(5),
                new SeedMove(troubleshooting, 3));
        seedCase("Mast 312 power failure", "No power since 06:00", received, Duration.ofHours(2));
        seedCase("Mast 554 damaged antenna", "Antenna bent, replacement ordered", received, Duration.ofHours(60),
                new SeedMove(troubleshooting, 3),
                new SeedMove(waitingForPart, 8));
    }

    // A move to the next step, a number of hours after the previous event
    private record SeedMove(Step to, int hoursLater) {}

    // Saves a case that was created in the past, with one history entry per move.
    // No events are published here, since the listeners always use the current time.
    private void seedCase(String title, String description, Step start, Duration createdAgo, SeedMove... moves) {
        Instant occurredAt = Instant.now().minus(createdAgo);

        Case managed = caseRepository.save(new Case(title, description, start.getCaseType(), start));
        historyEntryRepository.save(new HistoryEntry(managed, EventType.CREATED, null, start, occurredAt));

        for (SeedMove move : moves) {
            Step from = managed.getCurrentStep();
            occurredAt = occurredAt.plus(Duration.ofHours(move.hoursLater()));

            managed.moveTo(move.to());
            historyEntryRepository.save(new HistoryEntry(managed, EventType.STEP_TRANSITION, from, move.to(), occurredAt));
        }
    }
}
