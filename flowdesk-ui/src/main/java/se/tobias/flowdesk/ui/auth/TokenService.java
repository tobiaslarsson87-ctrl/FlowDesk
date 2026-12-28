package se.tobias.flowdesk.ui.auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

// Signs a short-lived JWT that tells the other services who is logged in
@Service
public class TokenService {
    private static final Duration LIFETIME = Duration.ofMinutes(5);

    private final JwtEncoder jwtEncoder;

    public TokenService(@Value("${flowdesk.jwt.secret}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        SecretKey key = new SecretKeySpec(keyBytes, "HmacSHA256");

        this.jwtEncoder = NimbusJwtEncoder.withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    public String createToken(LoggedInUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(LIFETIME);

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.username())
                .claim("role", user.roleName())
                .claim("clearance", user.clearanceLevel())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();

        JwtEncoderParameters parameters = JwtEncoderParameters.from(header, claims);
        return jwtEncoder.encode(parameters).getTokenValue();
    }
}
