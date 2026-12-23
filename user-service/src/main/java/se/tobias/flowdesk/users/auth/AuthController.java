package se.tobias.flowdesk.users.auth;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.tobias.flowdesk.users.auth.dto.VerifyRequest;
import se.tobias.flowdesk.users.auth.dto.VerifyResponse;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/verify")
    public VerifyResponse verify (@Valid @RequestBody VerifyRequest request) {
        return authService.verify(request);
    }
}
