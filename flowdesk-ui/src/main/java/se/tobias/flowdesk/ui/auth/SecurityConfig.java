package se.tobias.flowdesk.ui.auth;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.servlet.CookieSameSiteSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Long lifetime – the user stays logged in until logging out
    private static final int REMEMBER_ME_SECONDS = (int) Duration.ofDays(365).toSeconds();

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RememberMeUserDetailsService userDetailsService,
            @Value("${flowdesk.remember-me.key}") String rememberMeKey) throws Exception {

        // Open for the smoke test in CI
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers("/actuator/health").permitAll());

        http.rememberMe(rememberMe -> rememberMe
                .key(rememberMeKey)                         // signs the cookie
                .userDetailsService(userDetailsService)     // fetches the user for a new session
                .alwaysRemember(true)                       // no checkbox needed
                .tokenValiditySeconds(REMEMBER_ME_SECONDS));

        http.with(VaadinSecurityConfigurer.vaadin(), vaadin -> vaadin
                .loginView(LoginView.class));

        return http.build();
    }

    // The cookie is not sent with form posts from other sites
    @Bean
    public CookieSameSiteSupplier rememberMeSameSite() {
        return CookieSameSiteSupplier.ofLax().whenHasName("remember-me");
    }
}
