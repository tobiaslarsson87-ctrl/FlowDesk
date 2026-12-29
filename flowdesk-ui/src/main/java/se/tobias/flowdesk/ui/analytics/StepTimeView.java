package se.tobias.flowdesk.ui.analytics;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;
import se.tobias.flowdesk.ui.analytics.dto.StepTimeRep;
import se.tobias.flowdesk.ui.cases.CaseClient;
import se.tobias.flowdesk.ui.cases.CaseListView;
import se.tobias.flowdesk.ui.cases.dto.CaseTypeRep;

import java.util.List;
import java.util.Locale;

@Route("step-times")                      // http://localhost:8080/step-times
@PageTitle("Time per step | FlowDesk")
@PermitAll                                // every logged-in user
public class StepTimeView extends VerticalLayout {
    private static final Logger logger = LoggerFactory.getLogger(StepTimeView.class);

    private final AnalyticsClient analyticsClient;
    private final Grid<StepTimeRep> grid = new Grid<>(StepTimeRep.class, false);
    private final Span message = new Span();

    public StepTimeView(CaseClient caseClient, AnalyticsClient analyticsClient) {
        this.analyticsClient = analyticsClient;

        // One row per step
        grid.addColumn(StepTimeRep::stepName).setHeader("Step");
        grid.addColumn(stepTime -> formatHours(stepTime.averageHours())).setHeader("Average time");
        grid.addColumn(StepTimeRep::count).setHeader("Based on (number of times)");
        grid.setAllRowsVisible(true);     // the grid is as high as its content

        // Dropdown – a new choice loads new numbers
        ComboBox<CaseTypeRep> caseTypeField = new ComboBox<>("Case type");
        caseTypeField.setItemLabelGenerator(CaseTypeRep::name);
        caseTypeField.addValueChangeListener(event -> showStepTimes(event.getValue()));

        add(new RouterLink("Back to cases", CaseListView.class), new H2("Time per step"), caseTypeField, message, grid);

        // Choose the first case type, so the page is not empty when it opens
        List<CaseTypeRep> caseTypes = caseClient.findAllCaseTypes();
        caseTypeField.setItems(caseTypes);
        if (!caseTypes.isEmpty()) {
            caseTypeField.setValue(caseTypes.getFirst());
        }
    }

    private void showStepTimes(CaseTypeRep caseType) {
        // Start clean, so old numbers are never shown for a new choice
        grid.setItems(List.of());
        grid.setVisible(false);           // hidden until there is something to show
        message.setText("");

        if (caseType == null) {
            return;
        }

        try {
            List<StepTimeRep> stepTimes = analyticsClient.findStepTimes(caseType.id());

            if (stepTimes.isEmpty()) {
                message.setText("No case of this type has left a step yet");
                return;
            }

            grid.setItems(stepTimes);
            grid.setVisible(true);
        } catch (RestClientException e) {
            // analytics-service is down – the rest of FlowDesk keeps working
            logger.error("Could not fetch step times", e);
            message.setText("Step times are unavailable right now");
            Notification.show("Step times are unavailable right now", 5000, Notification.Position.TOP_CENTER);
        }
    }

    // Always one decimal and a decimal point, e.g. "7.5 h"
    private String formatHours(double hours) {
        return String.format(Locale.ENGLISH, "%.1f h", hours);
    }
}
