package se.tobias.flowdesk.ui.auth;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import se.tobias.flowdesk.ui.auth.dto.VerifiedUserRep;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

// The logged-in user, kept in the session. Clearance is needed later for the JWT.
public record LoggedInUser(String username, String roleName, int clearanceLevel) implements UserDetails {
    private static final String NO_PASSWORD = "not-stored-in-ui";

    public static LoggedInUser from(VerifiedUserRep verified) {
        return new LoggedInUser(verified.username(), verified.roleName(), verified.clearanceLevel());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String authority = "ROLE_" + roleName.toUpperCase(Locale.ROOT);
        return List.of(new SimpleGrantedAuthority(authority));
    }

    @Override
    public String getUsername() {
        return username;
    }

    // The real password is never stored in the UI. Spring Security requires a non-empty
    // value here to create the remember-me cookie, which is protected by the secret key.
    @Override
    public String getPassword() {
        return NO_PASSWORD;
    }
}
