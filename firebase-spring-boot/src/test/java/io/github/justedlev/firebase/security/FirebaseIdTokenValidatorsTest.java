package io.github.justedlev.firebase.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class FirebaseIdTokenValidatorsTest {
    private static final String PROJECT_ID = "demo-project";
    private static KeyPair keyPair;
    private static NimbusJwtDecoder decoder;

    @BeforeAll
    static void setUp() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();
        decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) keyPair.getPublic()).build();
        decoder.setJwtValidator(FirebaseIdTokenValidators.create(PROJECT_ID));
    }

    @Test
    void acceptsValidToken() throws Exception {
        var jwt = decoder.decode(token(UnaryOperator.identity()));

        assertThat(jwt.getSubject()).isEqualTo("user-1");
        assertThat(jwt.getAudience()).containsExactly(PROJECT_ID);
    }

    @Test
    void rejectsOtherAudience() throws Exception {
        assertRejected(token(claims -> claims.audience("other-project")));
    }

    @Test
    void rejectsOtherIssuer() throws Exception {
        assertRejected(token(claims -> claims.issuer(FirebaseIdTokenValidators.ISSUER_PREFIX + "other-project")));
    }

    @Test
    void rejectsExpiredToken() throws Exception {
        var now = Instant.now();
        assertRejected(token(claims -> claims
                .issueTime(Date.from(now.minus(Duration.ofHours(2))))
                .expirationTime(Date.from(now.minus(Duration.ofMinutes(5))))));
    }

    @Test
    void rejectsTokenWithoutExpiry() throws Exception {
        assertRejected(token(claims -> claims.expirationTime(null)));
    }

    @Test
    void rejectsEmptySubject() throws Exception {
        assertRejected(token(claims -> claims.subject("")));
    }

    @Test
    void rejectsIssuedAtInFuture() throws Exception {
        assertRejected(token(claims -> claims.issueTime(Date.from(Instant.now().plus(Duration.ofMinutes(10))))));
    }

    @Test
    void rejectsAuthTimeInFuture() throws Exception {
        var future = Instant.now().plus(Duration.ofMinutes(10)).getEpochSecond();
        assertRejected(token(claims -> claims.claim(FirebaseIdTokenValidators.AUTH_TIME, future)));
    }

    @Test
    void rejectsMissingAuthTime() throws Exception {
        assertRejected(token(claims -> claims.claim(FirebaseIdTokenValidators.AUTH_TIME, null)));
    }

    @Test
    void requiresProjectId() {
        assertThatIllegalArgumentException().isThrownBy(() -> FirebaseIdTokenValidators.create(" "));
    }

    private static void assertRejected(String token) {
        assertThatExceptionOfType(JwtValidationException.class).isThrownBy(() -> decoder.decode(token));
    }

    private static String token(UnaryOperator<JWTClaimsSet.Builder> customizer) throws Exception {
        var now = Instant.now();
        var claims = new JWTClaimsSet.Builder()
                .issuer(FirebaseIdTokenValidators.ISSUER_PREFIX + PROJECT_ID)
                .audience(PROJECT_ID)
                .subject("user-1")
                .issueTime(Date.from(now.minusSeconds(30)))
                .expirationTime(Date.from(now.plus(Duration.ofHours(1))))
                .claim(FirebaseIdTokenValidators.AUTH_TIME, now.minusSeconds(60).getEpochSecond());
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), customizer.apply(claims).build());
        jwt.sign(new RSASSASigner(keyPair.getPrivate()));
        return jwt.serialize();
    }
}
