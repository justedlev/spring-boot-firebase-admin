package io.github.justedlev.firebase;

import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;

/**
 * Connection details for the Firebase Emulator Suite, such as those provided for a Testcontainers container annotated
 * with {@code @ServiceConnection}.
 * <p>
 * When a bean of this type exists, its hosts apply to every Firebase app the starter creates (the {@code default} app
 * and the apps under {@code firebase.apps}) and take precedence over the {@code firebase.apps.<app>.emulator.*}
 * properties. A {@code null} host leaves that service as configured.
 * <p>
 * The Admin SDK reads the Authentication emulator host only process-wide, so {@link #getAuthHost()} switches every
 * {@code FirebaseAuth} instance in the JVM to the emulator while the application context is open.
 */
public interface FirebaseEmulatorConnectionDetails extends ConnectionDetails {
    /**
     * Authentication emulator host as {@code host:port}, applied like the {@code FIREBASE_AUTH_EMULATOR_HOST}
     * environment variable.
     */
    default @Nullable String getAuthHost() {
        return null;
    }

    /**
     * Realtime Database emulator host as {@code host:port}, applied like
     * {@code firebase.apps.<app>.emulator.database-host}.
     */
    default @Nullable String getDatabaseHost() {
        return null;
    }

    /**
     * Cloud Firestore emulator host as {@code host:port}, applied like
     * {@code firebase.apps.<app>.emulator.firestore-host}.
     */
    default @Nullable String getFirestoreHost() {
        return null;
    }
}
