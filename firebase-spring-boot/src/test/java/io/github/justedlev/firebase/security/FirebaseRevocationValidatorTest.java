package io.github.justedlev.firebase.security;

import com.google.firebase.ErrorCode;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FirebaseRevocationValidatorTest {
    private static final Jwt TOKEN = Jwt.withTokenValue("id-token").header("alg", "RS256").subject("user-1").build();

    private final FirebaseAuth firebaseAuth = mock(FirebaseAuth.class);
    private final FirebaseRevocationValidator validator = new FirebaseRevocationValidator(firebaseAuth);

    @Test
    void acceptsTokenThatIsNotRevoked() throws Exception {
        when(firebaseAuth.verifyIdToken("id-token", true)).thenReturn(mock(FirebaseToken.class));

        assertThat(validator.validate(TOKEN).hasErrors()).isFalse();
        verify(firebaseAuth).verifyIdToken("id-token", true);
    }

    @Test
    void rejectsRevokedToken() throws Exception {
        when(firebaseAuth.verifyIdToken("id-token", true)).thenThrow(authException(AuthErrorCode.REVOKED_ID_TOKEN));

        assertThat(validator.validate(TOKEN).getErrors())
                .singleElement()
                .returns(OAuth2ErrorCodes.INVALID_TOKEN, OAuth2Error::getErrorCode)
                .returns("The Firebase ID token has been revoked", OAuth2Error::getDescription);
    }

    @Test
    void rejectsDisabledUser() throws Exception {
        when(firebaseAuth.verifyIdToken("id-token", true)).thenThrow(authException(AuthErrorCode.USER_DISABLED));

        assertThat(validator.validate(TOKEN).getErrors())
                .singleElement()
                .returns("The Firebase user is disabled", OAuth2Error::getDescription);
    }

    @Test
    void rejectsTokenWhenBackendFails() throws Exception {
        when(firebaseAuth.verifyIdToken("id-token", true)).thenThrow(authException(null));

        assertThat(validator.validate(TOKEN).getErrors())
                .singleElement()
                .returns(OAuth2ErrorCodes.INVALID_TOKEN, OAuth2Error::getErrorCode)
                .returns("The Firebase ID token could not be verified", OAuth2Error::getDescription);
    }

    private static FirebaseAuthException authException(AuthErrorCode code) {
        return new FirebaseAuthException(ErrorCode.UNAVAILABLE, "failed", null, null, code);
    }
}
