package se.tobias.flowdesk.users.auth.dto;
import se.tobias.flowdesk.users.user.AppUser;

// Never contains the password hash
public record VerifyResponse(String username, String roleName, int clearanceLevel) {
    public static VerifyResponse from(AppUser appUser) {
        return new VerifyResponse(
                appUser.getUsername(),
                appUser.getUserRole().getName(),
                appUser.getClearanceLevel()
        );
    }
}
