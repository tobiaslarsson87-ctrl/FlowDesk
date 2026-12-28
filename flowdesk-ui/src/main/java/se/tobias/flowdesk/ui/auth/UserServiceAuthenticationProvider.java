package se.tobias.flowdesk.ui.auth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import se.tobias.flowdesk.ui.auth.dto.VerifiedUserRep;
import se.tobias.flowdesk.ui.auth.dto.VerifyRep;

@Component
public class UserServiceAuthenticationProvider implements AuthenticationProvider {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceAuthenticationProvider.class);

    private final UserClient userClient;

    public UserServiceAuthenticationProvider(UserClient userClient) {
        this.userClient = userClient;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = String.valueOf(authentication.getCredentials());

        try {
            VerifiedUserRep verified = userClient.verify(new VerifyRep(username, password));
            LoggedInUser user = LoggedInUser.from(verified);
            return UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());

        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest e) {
            // 401 = wrong credentials, 400 = blank field
            throw new BadCredentialsException("Invalid username or password");

        } catch (RestClientException e) {
            // Timeout, connection refused or an unexpected answer
            logger.error("Login failed: user-service call did not succeed", e);
            throw new AuthenticationServiceException("user-service is unavailable", e);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
