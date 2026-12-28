package se.tobias.flowdesk.users.common;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import se.tobias.flowdesk.users.role.UserRole;
import se.tobias.flowdesk.users.role.UserRoleRepository;
import se.tobias.flowdesk.users.user.AppUser;
import se.tobias.flowdesk.users.user.AppUserRepository;

@Component
@Profile("!test")   // HTTP tests create their own data
public class SampleData implements ApplicationRunner {
    // Development only – every seeded user gets the same password
    private static final String DEV_PASSWORD = "password";

    private final UserRoleRepository userRoleRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public SampleData(UserRoleRepository userRoleRepository,
                      AppUserRepository appUserRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRoleRepository = userRoleRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // Seed only once – keeps existing data in MySQL between restarts
        if (userRoleRepository.count() > 0) {
            return;
        }

        // Roles – clearance levels match requiredClearance on transitions in case-service
        UserRole reporter   = userRoleRepository.save(new UserRole("Reporter",   1));
        UserRole technician = userRoleRepository.save(new UserRole("Technician", 2));
        UserRole supervisor = userRoleRepository.save(new UserRole("Supervisor", 4));
        UserRole admin      = userRoleRepository.save(new UserRole("Admin",      5));

        // Users – passwords stored as BCrypt hashes
        String hash = passwordEncoder.encode(DEV_PASSWORD);
        appUserRepository.save(new AppUser("reporter",   hash, reporter));
        appUserRepository.save(new AppUser("technician", hash, technician));
        appUserRepository.save(new AppUser("supervisor", hash, supervisor));
        appUserRepository.save(new AppUser("admin",      hash, admin));
    }
}
