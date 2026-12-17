package io.github.justedlev.firebase;

import com.google.cloud.firestore.FirestoreOptions;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.util.EmulatorHelper;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Objects;

public record DefaultFirebaseOptionsFactory(FirebaseCredentialsFactory credsFactory) implements FirebaseOptionsFactory {
    @Override
    public FirebaseOptions create(FirebaseProperties properties) {
        var mapper = PropertyMapper.get();
        var ops = FirebaseOptions.builder();
        var emulator = Objects.requireNonNullElseGet(properties.getEmulator(), FirebaseEmulatorProperties::new);
        var dbUrl = properties.getDb() != null ? properties.getDb().getUrl() : null;
        mapper.from(properties.getDatabaseAuthVariableOverride()).to(ops::setDatabaseAuthVariableOverride);
        mapper.from(databaseUrl(dbUrl, emulator.getDatabaseHost()))
                .whenHasText()
                .to(ops::setDatabaseUrl);
        mapper.from(properties.getProjectId()).to(ops::setProjectId);
        mapper.from(properties.getStorage())
                .as(StorageProperties::getBucket)
                .whenHasText()
                .to(ops::setStorageBucket);
        mapper.from(properties.getServiceAccountId()).to(ops::setServiceAccountId);
        mapper.from(credsFactory.create(properties)).to(ops::setCredentials);
        mapper.from(properties.getConnectTimeout()).asInt(Duration::toMillis).to(ops::setConnectTimeout);
        mapper.from(properties.getReadTimeout()).asInt(Duration::toMillis).to(ops::setReadTimeout);
        mapper.from(properties.getWriteTimeout()).asInt(Duration::toMillis).to(ops::setWriteTimeout);
        mapper.from(emulator.getFirestoreHost())
                .whenHasText()
                .as(host -> firestoreEmulatorOptions(host, properties.getProjectId()))
                .to(ops::setFirestoreOptions);
        return ops.build();
    }

    /**
     * Applies the Realtime Database emulator host the same way the SDK applies {@code FIREBASE_DATABASE_EMULATOR_HOST}:
     * an emulator URL ({@code http://host:port/?ns=<namespace>}) carrying the namespace of the configured URL. The SDK
     * connects to such URLs with emulator credentials.
     */
    private static String databaseUrl(String url, String emulatorHost) {
        if (!StringUtils.hasText(emulatorHost)) {
            return url;
        }
        return EmulatorHelper.getEmulatorUrl(StringUtils.hasText(url) ? url : null, emulatorHost);
    }

    /**
     * {@code FirestoreClient} keeps the emulator host of these options when it applies the app's credentials and
     * project ID, and {@code FirestoreOptions} then switches to a plaintext channel with emulator credentials.
     */
    private static FirestoreOptions firestoreEmulatorOptions(String host, String projectId) {
        var builder = FirestoreOptions.newBuilder().setEmulatorHost(host);
        if (StringUtils.hasText(projectId)) {
            builder.setProjectId(projectId);
        }
        return builder.build();
    }
}
