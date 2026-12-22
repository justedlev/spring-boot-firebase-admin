package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

/**
 * Firebase Emulator Suite hosts for the services whose Admin SDK clients can be pointed at an emulator per app.
 * <p>
 * Firebase Authentication ({@code FIREBASE_AUTH_EMULATOR_HOST}) has no equivalent here: the Admin SDK reads that
 * variable process-wide and offers no per-app option. Cloud Storage has no emulator support in {@code StorageClient}.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseEmulatorProperties {
    /**
     * Realtime Database emulator host as {@code host:port}. Rewrites {@code db.url} to the emulator URL, keeping its
     * namespace, like the {@code FIREBASE_DATABASE_EMULATOR_HOST} environment variable.
     */
    private @Nullable String databaseHost;
    /**
     * Cloud Firestore emulator host as {@code host:port}, like the {@code FIRESTORE_EMULATOR_HOST} environment
     * variable.
     */
    private @Nullable String firestoreHost;
}
