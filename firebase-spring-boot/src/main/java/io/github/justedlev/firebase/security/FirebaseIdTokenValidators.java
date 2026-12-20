package io.github.justedlev.firebase.security;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.Objects;

/**
 * Validators for Firebase ID tokens, implementing the claim checks from
 * <a href="https://firebase.google.com/docs/auth/admin/verify-id-tokens#verify_id_tokens_using_a_third-party_jwt_library">
 * Verify ID tokens using a third-party JWT library</a>. The signature itself is checked by the
 * {@link org.springframework.security.oauth2.jwt.JwtDecoder JwtDecoder} against {@link #JWK_SET_URI}.
 */
public final class FirebaseIdTokenValidators {
    /**
     * Issuer of Firebase ID tokens, followed by the project ID.
     */
    public static final String ISSUER_PREFIX = "https://securetoken.google.com/";
    /**
     * Public keys that sign Firebase ID tokens, as a JSON Web Key Set.
     */
    public static final String JWK_SET_URI =
            "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com";
    static final String AUTH_TIME = "auth_time";
    private static final Duration CLOCK_SKEW = Duration.ofSeconds(60);

    private FirebaseIdTokenValidators() {
    }

    /**
     * Creates a validator that accepts only ID tokens issued for the given Firebase project.
     *
     * @param projectId the Firebase project ID, which is both the audience and part of the issuer
     * @return the validator
     */
    public static OAuth2TokenValidator<Jwt> create(String projectId) {
        return create(projectId, Clock.systemUTC());
    }

    static OAuth2TokenValidator<Jwt> create(String projectId, Clock clock) {
        Assert.hasText(projectId, "projectId must not be empty");
        var timestamps = new JwtTimestampValidator(CLOCK_SKEW);
        timestamps.setClock(clock);
        return new DelegatingOAuth2TokenValidator<>(
                timestamps,
                // JwtTimestampValidator accepts tokens without exp in Spring Security 6
                new JwtClaimValidator<Object>(JwtClaimNames.EXP, Objects::nonNull),
                new JwtIssuerValidator(ISSUER_PREFIX + projectId),
                new JwtClaimValidator<Collection<String>>(JwtClaimNames.AUD, aud -> aud.contains(projectId)),
                new JwtClaimValidator<String>(JwtClaimNames.SUB, StringUtils::hasText),
                notInFuture(JwtClaimNames.IAT, clock),
                notInFuture(AUTH_TIME, clock)
        );
    }

    private static OAuth2TokenValidator<Jwt> notInFuture(String claim, Clock clock) {
        return new JwtClaimValidator<>(claim, value -> {
            var instant = toInstant(value);
            return instant != null && !instant.isAfter(clock.instant().plus(CLOCK_SKEW));
        });
    }

    private static Instant toInstant(Object value) {
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof Date date) {
            return date.toInstant();
        }
        if (value instanceof Number seconds) {
            return Instant.ofEpochSecond(seconds.longValue());
        }
        return null;
    }
}
