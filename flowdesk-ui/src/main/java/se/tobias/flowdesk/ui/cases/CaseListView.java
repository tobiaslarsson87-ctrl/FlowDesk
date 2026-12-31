package se.tobias.flowdesk.ui.cases;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.client.HttpClientErrorException;
import se.tobias.flowdesk.ui.analytics.StepTimeView;
import se.tobias.flowdesk.ui.auth.LoggedInUser;
import se.tobias.flowdesk.ui.cases.dto.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

//LEARNING Vaadin: help from claude

@Route("")                          // the start page: http://localhost:8080/
@PageTitle("Cases | FlowDesk")      // text in the browser tab
@PermitAll    // every logged-in user
public class CaseListView extends VerticalLayout {
    // Only decides if the button is shown – case-service enforces the rule (see CaseService.delete)
    private static final int DELETE_CLEARANCE = 5;

    public CaseListView(CaseClient caseClient, AuthenticationContext authenticationContext) {

        // Header – who is logged in, and a logout button (also deletes the remember-me cookie)
        LoggedInUser user = authenticationContext.getAuthenticatedUser(LoggedInUser.class).orElseThrow();
        Span userLabel = new Span("Logged in as " + user.username() + " (" + user.roleName() + ")");
        Button logoutButton = new Button("Log out", click -> authenticationContext.logout());

        RouterLink stepTimesLink = new RouterLink("Time per step", StepTimeView.class);

        HorizontalLayout header = new HorizontalLayout(new H2("Cases"), userLabel, stepTimesLink, logoutButton);
        header.setAlignItems(Alignment.CENTER);

        // 1. Create the grid – "false" means: no automatic columns, we choose them
        Grid<CaseRep> grid = new Grid<>(CaseRep.class, false);
        grid.addColumn(CaseRep::id).setHeader("ID");
        grid.addColumn(CaseRep::title).setHeader("Title");
        grid.addColumn(CaseRep::caseType).setHeader("Type");
        grid.addColumn(CaseRep::step).setHeader("Step");

        // 2. Fetch the first page from case-service
        PageRep firstPage = caseClient.findAll(0, 50);
        List<CaseRep> cases = firstPage.content();

        // 3. Put the rows in the grid
        grid.setItems(cases);

        // Dropdown with case types from case-service
        ComboBox<CaseTypeRep> caseTypeField = new ComboBox<>("Case type");
        caseTypeField.setItems(caseClient.findAllCaseTypes());
        caseTypeField.setItemLabelGenerator(CaseTypeRep::name);

        // Text fields for the new case
        TextField titleField = new TextField("Title");
        titleField.setRequired(true);
        titleField.setMaxLength(255);

        TextArea descriptionField = new TextArea("Description");
        descriptionField.setMaxLength(2000);

        caseTypeField.setRequired(true);

        // 6. Save button – sends the form to case-service
        Button saveButton = new Button("Create case");
        saveButton.setDisableOnClick(true);   // prevents double clicks while saving

        saveButton.addClickListener(click -> {
            try {
                CaseTypeRep selectedType = caseTypeField.getValue();
                if (selectedType == null) {
                    Notification.show("Please select a case type", 3000, Notification.Position.TOP_CENTER);
                    return;
                }

                CreateCaseRep request = new CreateCaseRep(
                        titleField.getValue(),
                        descriptionField.getValue(),
                        selectedType.id()
                );

                CaseRep created = caseClient.create(request);

                // Refresh the grid so the new case shows up
                PageRep refreshed = caseClient.findAll(0, 50);
                grid.setItems(refreshed.content());

                // Clear the form for the next case
                titleField.clear();
                descriptionField.clear();
                caseTypeField.clear();

                Notification.show("Case " + created.id() + " created", 3000, Notification.Position.TOP_CENTER);

            } catch (HttpClientErrorException e) {
                // case-service answered with 4xx, e.g. 400 for an empty title
                Notification.show("Could not create case: " + e.getStatusText(), 5000, Notification.Position.TOP_CENTER);

            } finally {
                saveButton.setEnabled(true);   // re-enable the button whatever happened
            }
        });

        // Group the fields into a form
        FormLayout form = new FormLayout(titleField, descriptionField, caseTypeField, saveButton);

        // Timestamp format
        DateTimeFormatter timeFormatter = DateTimeFormatter
                .ofPattern("d MMM HH:mm", Locale.ENGLISH)
                .withZone(ZoneId.of("Europe/Stockholm"));

        // History grid – shows the timeline for the selected case
        Grid<HistoryEntryRep> historyGrid = new Grid<>(HistoryEntryRep.class, false);
        historyGrid.addColumn(entry -> timeFormatter.format(entry.occurredAt())).setHeader("When");
        historyGrid.addColumn(HistoryEntryRep::eventType).setHeader("Event");
        historyGrid.addColumn(HistoryEntryRep::fromStepName).setHeader("From");
        historyGrid.addColumn(HistoryEntryRep::toStepName).setHeader("To");

        // Buttons for the next allowed steps of the selected case
        HorizontalLayout transitionButtons = new HorizontalLayout();

        // Delete button – hidden until a case is selected, and never shown below clearance 5
        boolean mayDelete = user.clearanceLevel() >= DELETE_CLEARANCE;
        Button deleteButton = new Button("Delete case");
        deleteButton.addThemeVariants(ButtonVariant.ERROR);
        deleteButton.setVisible(false);
        deleteButton.addClickListener(click -> confirmDelete(grid.asSingleSelect().getValue(), grid, caseClient));

        grid.asSingleSelect().addValueChangeListener(event -> {
            CaseRep selected = event.getValue();
            transitionButtons.removeAll();                      // clear buttons from the previous selection
            deleteButton.setVisible(mayDelete && selected != null);

            if (selected == null) {
                historyGrid.setItems(List.of());
                return;
            }

            // Timeline for the selected case
            historyGrid.setItems(caseClient.findHistory(selected.id()));

            // One button per allowed next step – case-service only returns moves the user has clearance for
            List<AllowedTransitionRep> allowed = caseClient.findAllowedTransitions(selected.id());

            if (allowed.isEmpty()) {
                transitionButtons.add(new Span("No moves available for you in this step"));
            }

            for (AllowedTransitionRep option : allowed) {
                Button moveButton = new Button("Move to " + option.toStepName());
                moveButton.setDisableOnClick(true);

                moveButton.addClickListener(click -> {
                    try {
                        CaseRep moved = caseClient.transition(selected.id(), option.toStepId());

                        // Refresh the list and keep the moved case selected
                        grid.setItems(caseClient.findAll(0, 50).content());
                        grid.select(moved);

                        Notification.show("Moved to " + moved.step(), 3000, Notification.Position.TOP_CENTER);
                    } catch (HttpClientErrorException.Forbidden e) {
                        // 403 – the required clearance was raised after the buttons were shown
                        Notification.show("Your role is not allowed to make this move", 5000, Notification.Position.TOP_CENTER);
                    } catch (HttpClientErrorException e) {
                        Notification.show("Could not move case: " + e.getStatusText(), 5000, Notification.Position.TOP_CENTER);
                        moveButton.setEnabled(true);
                    }
                });

                transitionButtons.add(moveButton);
            }
        });

        // 4. Add the heading and the grid to the page
        HorizontalLayout caseActions = new HorizontalLayout(transitionButtons, deleteButton);
        add(header, form, grid, caseActions,  new H3("History"), historyGrid);
        setSizeFull();
    }

    // Asks first, since a deleted case cannot be restored
    private void confirmDelete(CaseRep selected, Grid<CaseRep> grid, CaseClient caseClient) {
        if (selected == null) {
            return;
        }

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete case " + selected.id() + "?");
        dialog.setText("\"" + selected.title() + "\" and its history will be deleted permanently.");
        dialog.setCancelable(true);                      // adds a Cancel button
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");   // red button
        dialog.addConfirmListener(event -> deleteCase(selected, grid, caseClient));
        dialog.open();
    }

    private void deleteCase(CaseRep selected, Grid<CaseRep> grid, CaseClient caseClient) {
        try {
            caseClient.delete(selected.id());
            Notification.show("Case " + selected.id() + " deleted", 3000, Notification.Position.TOP_CENTER);

        } catch (HttpClientErrorException.Forbidden e) {
            Notification.show("Your role is not allowed to delete cases", 5000, Notification.Position.TOP_CENTER);
            return;

        } catch (HttpClientErrorException.NotFound e) {
            // Someone else deleted it first – continue, so it disappears from the list
            Notification.show("The case was already deleted", 5000, Notification.Position.TOP_CENTER);

        } catch (HttpClientErrorException e) {
            Notification.show("Could not delete case: " + e.getStatusText(), 5000, Notification.Position.TOP_CENTER);
            return;
        }

        // Deselecting also clears the history, the move buttons and the delete button
        grid.deselectAll();
        grid.setItems(caseClient.findAll(0, 50).content());
    }
}
