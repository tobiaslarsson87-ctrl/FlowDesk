package se.tobias.flowdesk.users.user.dto;
import se.tobias.flowdesk.users.user.AppUser;

// Never contains the password hash
public record AppUserResponse(String username, String roleName, int clearanceLevel) {
    public static AppUserResponse from(AppUser appUser) {
        return new AppUserResponse(
                appUser.getUsername(),
                appUser.getUserRole().getName(),
                appUser.getClearanceLevel()
        );
    }
}
