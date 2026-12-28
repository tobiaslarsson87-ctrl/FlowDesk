package se.tobias.flowdesk.users.user;

public class AppUserNotFoundException extends RuntimeException {
    public AppUserNotFoundException(String username) {
        super("User " + username + " not found");
    }
}
