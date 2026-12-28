package se.tobias.flowdesk.users.auth;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import se.tobias.flowdesk.users.auth.dto.VerifyRequest;
import se.tobias.flowdesk.users.auth.dto.VerifyResponse;
import se.tobias.flowdesk.users.user.AppUser;
import se.tobias.flowdesk.users.user.AppUserRepository;

@Service
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public VerifyResponse verify(VerifyRequest request) {
        AppUser appUser = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException());

        String requestPassword = request.password();
        String storedHash = appUser.getPassword();

        if (!passwordEncoder.matches(requestPassword, storedHash)) {
            throw new InvalidCredentialsException();
        }

        return VerifyResponse.from(appUser);
    }
}
