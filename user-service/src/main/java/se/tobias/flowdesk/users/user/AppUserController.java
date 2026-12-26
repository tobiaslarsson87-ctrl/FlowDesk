package se.tobias.flowdesk.users.user;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.users.user.dto.AppUserResponse;

@RestController
@RequestMapping("/api/v1/users")
public class AppUserController {
    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    // Used by flowdesk-ui when a remember-me cookie starts a new session
    @GetMapping("/{username}")
    public AppUserResponse findByUsername(@PathVariable String username) {
        return appUserService.findByUsername(username);
    }
}
