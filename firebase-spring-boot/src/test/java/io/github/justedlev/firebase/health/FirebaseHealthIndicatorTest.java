package io.github.justedlev.firebase.health;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.health.contributor.Status;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseHealthIndicatorTest {
    private static final String TOKEN = "secret-token-value";

    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void up_whenCredentialsHaveValidToken() {
        var app = app("up", GoogleCredentials.create(token(Instant.now().plus(1, ChronoUnit.HOURS))));

        var health = new FirebaseHealthIndicator(app).health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails())
                .containsEntry("app", "up")
                .containsEntry("projectId", "test-project");
        assertThat(health.getDetails().values()).noneMatch(value -> String.valueOf(value).contains(TOKEN));
    }

    @Test
    void up_whenExpiredTokenCanBeRefreshed() {
        var credentials = new GoogleCredentials(token(Instant.now().minus(1, ChronoUnit.HOURS))) {
            @Override
            public AccessToken refreshAccessToken() {
                return token(Instant.now().plus(1, ChronoUnit.HOURS));
            }
        };

        var health = new FirebaseHealthIndicator(app("refresh", credentials)).health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
    }

    @Test
    @DisabledIfEnvironmentVariable(named = "FIREBASE_AUTH_EMULATOR_HOST", matches = ".+", disabledReason = "the SDK uses emulator credentials")
    void down_whenRefreshFails() {
        var credentials = new GoogleCredentials() {
            @Override
            public AccessToken refreshAccessToken() throws IOException {
                throw new IOException("invalid_grant");
            }
        };

        var health = new FirebaseHealthIndicator(app("down", credentials)).health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails())
                .containsEntry("app", "down")
                .containsEntry("error", "java.io.IOException: invalid_grant");
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "FIREBASE_AUTH_EMULATOR_HOST", matches = ".+")
    void up_inEmulatorMode_evenWhenRefreshWouldFail() {
        var credentials = new GoogleCredentials() {
            @Override
            public AccessToken refreshAccessToken() throws IOException {
                throw new IOException("invalid_grant");
            }
        };

        var health = new FirebaseHealthIndicator(app("emulator", credentials)).health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
    }

    @Test
    void down_whenAppIsDeleted() {
        var app = app("deleted", GoogleCredentials.create(token(Instant.now().plus(1, ChronoUnit.HOURS))));
        var indicator = new FirebaseHealthIndicator(app);
        app.delete();

        assertThat(indicator.health().getStatus()).isEqualTo(Status.DOWN);
    }

    private static FirebaseApp app(String name, GoogleCredentials credentials) {
        var options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId("test-project")
                .build();
        return FirebaseApp.initializeApp(options, name);
    }

    private static AccessToken token(Instant expiresAt) {
        return new AccessToken(TOKEN, Date.from(expiresAt));
    }
}
