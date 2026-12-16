package io.github.justedlev.firebase.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties for authenticating requests with Firebase ID tokens through Spring Security's
 * OAuth2 resource server support.
 */
@Data
@ConfigurationProperties(FirebaseResourceServerProperties.PREFIX)
public class FirebaseResourceServerProperties {
    public static final String PREFIX = "firebase.resource-server";

    /**
     * Whether to register a JwtDecoder that accepts Firebase ID tokens.
     */
    private boolean enabled;
    /**
     * Firebase project whose ID tokens are accepted. Defaults to 'firebase.apps.default.project-id'.
     */
    private String projectId;
    /**
     * Whether to reject revoked tokens and tokens of disabled users. Calls the Firebase Auth backend
     * for every request and requires the default app's FirebaseAuth bean ('firebase.apps.default.auth.enabled').
     */
    private boolean checkRevoked;
}
