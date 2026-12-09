package bg.tu.pharmacy.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("app.jwt")
public record JwtProperties(
        /* HS256 needs a key of at least 256 bits. Empty means JWT_SECRET is not set (see application.properties). */
        @NotNull(message = SECRET_MISSING) @Size(min = 32, message = SECRET_MISSING) String secret,
        @NotNull Duration expiration,
        @NotBlank String issuer) {

    static final String SECRET_MISSING =
            "is missing or too short. Set the JWT_SECRET environment variable to at least 32 characters";
}
