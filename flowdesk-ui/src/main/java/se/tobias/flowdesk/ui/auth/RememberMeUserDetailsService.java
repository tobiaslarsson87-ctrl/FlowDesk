package se.tobias.flowdesk.ui.auth;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import se.tobias.flowdesk.ui.auth.dto.VerifiedUserRep;

// Used when a remember-me cookie starts a new session.
// Role and clearance are fetched again, so changes made by an administrator take effect.
@Service
public class RememberMeUserDetailsService implements UserDetailsService {
    private final UserClient userClient;

    public RememberMeUserDetailsService(UserClient userClient) {
        this.userClient = userClient;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        try {
            VerifiedUserRep user = userClient.findByUsername(username);
            return LoggedInUser.from(user);

        } catch (HttpClientErrorException.NotFound e) {
            // The user has been removed – Spring Security deletes the cookie
            throw new UsernameNotFoundException("User no longer exists");
        }
    }
}
