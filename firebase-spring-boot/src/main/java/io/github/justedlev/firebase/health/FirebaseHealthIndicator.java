package io.github.justedlev.firebase.health;

import com.google.firebase.FirebaseApp;
import com.google.firebase.ImplFirebaseTrampolines;
import org.springframework.boot.health.contributor.AbstractHealthIndicator;
import org.springframework.boot.health.contributor.Health;

import java.util.Objects;

/**
 * Reports whether the credentials of a {@link FirebaseApp} can obtain an access token.
 * <p>
 * The check calls {@code GoogleCredentials.refreshIfExpired()}, so it reuses a cached token while it is valid
 * and contacts the token endpoint only when the token has expired. It does not call Firestore, the Realtime
 * Database or any other Firebase service. The details contain the app name and project ID only, never the
 * token or any credential material.
 */
public class FirebaseHealthIndicator extends AbstractHealthIndicator {
    private final FirebaseApp app;

    public FirebaseHealthIndicator(FirebaseApp app) {
        super("Firebase health check failed");
        this.app = Objects.requireNonNull(app, "app");
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) throws Exception {
        builder.withDetail("app", app.getName());
        var projectId = app.getOptions().getProjectId();
        if (projectId != null) {
            builder.withDetail("projectId", projectId);
        }
        // FirebaseOptions#getCredentials is package-private; the SDK exposes it to its own packages
        // through this public trampoline, which also fails if the app has been deleted
        ImplFirebaseTrampolines.getCredentials(app).refreshIfExpired();
        builder.up();
    }
}
