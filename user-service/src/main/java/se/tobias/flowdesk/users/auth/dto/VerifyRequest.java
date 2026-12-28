package se.tobias.flowdesk.users.auth.dto;
import jakarta.validation.constraints.NotBlank;

public record VerifyRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
