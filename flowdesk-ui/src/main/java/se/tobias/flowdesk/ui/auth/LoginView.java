package se.tobias.flowdesk.ui.auth;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "login", autoLayout = false)
@PageTitle("Login | FlowDesk")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final LoginForm loginForm = new LoginForm();

    public LoginView() {
        loginForm.setAction("login");                      // posts to Spring Security
        loginForm.setForgotPasswordButtonVisible(false);   // an administrator handles accounts

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        add(new H1("FlowDesk"), loginForm);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Spring Security redirects to /login?error after a failed login
        boolean loginFailed = event.getLocation()
                .getQueryParameters()
                .getParameters()
                .containsKey("error");
        loginForm.setError(loginFailed);
    }
}
