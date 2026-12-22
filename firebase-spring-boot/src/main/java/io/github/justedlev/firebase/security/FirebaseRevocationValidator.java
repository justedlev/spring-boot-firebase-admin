package io.github.justedlev.firebase.security;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.Assert;

/**
 * Rejects ID tokens that were revoked, or whose user was disabled, by calling
 * {@link FirebaseAuth#verifyIdToken(String, boolean)} with {@code checkRevoked = true}.
 * <p>
 * This makes a request to the Firebase Auth backend for every token, and rejects the token
 * whenever that request fails, so it fails closed.
 */
public class FirebaseRevocationValidator implements OAuth2TokenValidator<Jwt> {
    private final FirebaseAuth firebaseAuth;

    public FirebaseRevocationValidator(FirebaseAuth firebaseAuth) {
        Assert.notNull(firebaseAuth, "firebaseAuth must not be null");
        this.firebaseAuth = firebaseAuth;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        try {
            firebaseAuth.verifyIdToken(token.getTokenValue(), true);
            return OAuth2TokenValidatorResult.success();
        } catch (FirebaseAuthException e) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, describe(e.getAuthErrorCode()), null));
        }
    }

    private static String describe(AuthErrorCode code) {
        if (code == AuthErrorCode.REVOKED_ID_TOKEN) {
            return "The Firebase ID token has been revoked";
        }
        if (code == AuthErrorCode.USER_DISABLED) {
            return "The Firebase user is disabled";
        }
        return "The Firebase ID token could not be verified";
    }
}
