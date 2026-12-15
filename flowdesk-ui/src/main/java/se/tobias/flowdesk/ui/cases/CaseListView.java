package se.tobias.flowdesk.ui.cases;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;

//LEARNING Vaadin: help from claude

@Route("")                          // the start page: http://localhost:8080/
@PageTitle("Cases | FlowDesk")      // text in the browser tab
public class CaseListView extends VerticalLayout {

    public CaseListView(CaseClient caseClient) {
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

        // 4. Add the heading and the grid to the page
        add(new H2("Cases"), grid);
        setSizeFull();
    }
}
