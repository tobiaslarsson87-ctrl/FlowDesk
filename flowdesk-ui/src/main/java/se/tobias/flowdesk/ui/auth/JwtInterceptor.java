package se.tobias.flowdesk.ui.auth;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Runs before every call to another service – sends a new short-lived JWT for the logged-in user
@Component
public class JwtInterceptor implements ClientHttpRequestInterceptor {
    private final TokenService tokenService;

    public JwtInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LoggedInUser user = (LoggedInUser) authentication.getPrincipal();
        String token = tokenService.createToken(user);

        request.getHeaders().setBearerAuth(token);
        return execution.execute(request, body);
    }
}
