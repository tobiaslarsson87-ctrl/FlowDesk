package se.tobias.flowdesk.users.user;
import org.springframework.stereotype.Service;
import se.tobias.flowdesk.users.user.dto.AppUserResponse;

@Service
public class AppUserService {
    private final AppUserRepository appUserRepository;

    public AppUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUserResponse findByUsername(String username) {
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new AppUserNotFoundException(username));

        return AppUserResponse.from(appUser);
    }
}
