package io.github.justedlev.firebase;

import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.FirestoreOptions;
import com.google.firebase.FirebaseApp;
import com.google.firebase.ImplFirebaseTrampolines;
import com.google.firebase.cloud.FirestoreClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultFirebaseOptionsFactoryTest {
    private final GoogleCredentials credentials = GoogleCredentials.newBuilder().build();
    private final DefaultFirebaseOptionsFactory factory = new DefaultFirebaseOptionsFactory(props -> credentials);

    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void mapsAllProperties() {
        var props = FirebaseProperties.builder()
                .projectId("project")
                .serviceAccountId("sa@project.iam.gserviceaccount.com")
                .databaseAuthVariableOverride(Map.of("uid", "service"))
                .db(FirebaseDatabaseProperties.builder().url("https://project.firebaseio.com").build())
                .storage(StorageProperties.builder().bucket("project.appspot.com").build())
                .connectTimeout(Duration.ofSeconds(1))
                .readTimeout(Duration.ofSeconds(2))
                .writeTimeout(Duration.ofSeconds(3))
                .build();

        var options = factory.create(props);

        assertThat(options.getProjectId()).isEqualTo("project");
        assertThat(options.getServiceAccountId()).isEqualTo("sa@project.iam.gserviceaccount.com");
        assertThat(options.getDatabaseAuthVariableOverride()).containsEntry("uid", "service");
        assertThat(options.getDatabaseUrl()).isEqualTo("https://project.firebaseio.com");
        assertThat(options.getStorageBucket()).isEqualTo("project.appspot.com");
        assertThat(options.getConnectTimeout()).isEqualTo(1000);
        assertThat(options.getReadTimeout()).isEqualTo(2000);
        assertThat(options.getWriteTimeout()).isEqualTo(3000);
    }

    @Test
    void unsetPropertiesKeepSdkDefaults() {
        var options = factory.create(new FirebaseProperties());

        assertThat(options.getProjectId()).isNull();
        assertThat(options.getDatabaseUrl()).isNull();
        assertThat(options.getStorageBucket()).isNull();
        assertThat(options.getConnectTimeout()).isZero();
        assertThat(options.getReadTimeout()).isZero();
    }

    @Test
    void timeoutsBindFromDurationsAndPlainMillis() {
        var source = new MapConfigurationPropertySource(Map.of(
                "app.connect-timeout", "5s",
                "app.read-timeout", "1500"
        ));

        var props = new Binder(source).bind("app", FirebaseProperties.class).get();

        assertThat(props.getConnectTimeout()).isEqualTo(Duration.ofSeconds(5));
        assertThat(props.getReadTimeout()).isEqualTo(Duration.ofMillis(1500));
    }

    @Test
    void databaseEmulatorHostRewritesUrlKeepingNamespace() {
        var props = FirebaseProperties.builder()
                .db(FirebaseDatabaseProperties.builder().url("https://project-default-rtdb.firebaseio.com").build())
                .emulator(FirebaseEmulatorProperties.builder().databaseHost("localhost:9000").build())
                .build();

        var options = factory.create(props);

        assertThat(options.getDatabaseUrl()).isEqualTo("http://localhost:9000/?ns=project-default-rtdb");
    }

    @Test
    void databaseEmulatorHostWithoutUrlUsesDefaultNamespace() {
        var props = FirebaseProperties.builder()
                .emulator(FirebaseEmulatorProperties.builder().databaseHost("localhost:9000").build())
                .build();

        assertThat(factory.create(props).getDatabaseUrl()).isEqualTo("http://localhost:9000/?ns=default");
    }

    @Test
    void firestoreEmulatorHostReachesFirestoreClient() throws Exception {
        var props = FirebaseProperties.builder()
                .projectId("demo-project")
                .emulator(FirebaseEmulatorProperties.builder().firestoreHost("localhost:8080").build())
                .build();
        var app = FirebaseApp.initializeApp(factory.create(props), "firestore-emulator");

        var firestoreOptions = FirestoreClient.getFirestore(app).getOptions();

        assertThat(firestoreOptions.getEmulatorHost()).isEqualTo("localhost:8080");
        assertThat(firestoreOptions.getProjectId()).isEqualTo("demo-project");
        // The gRPC client uses these: a plaintext channel to the emulator and emulator credentials, not the app's
        assertThat(firestoreOptions.getTransportChannelProvider())
                .isInstanceOfSatisfying(InstantiatingGrpcChannelProvider.class,
                        provider -> assertThat(provider.getEndpoint()).isEqualTo("localhost:8080"));
        assertThat(firestoreOptions.getCredentialsProvider().getCredentials())
                .isInstanceOf(FirestoreOptions.EmulatorCredentials.class);
    }

    @Test
    void firestoreEmulatorHostWithoutProjectIdDoesNotFailOptions() {
        var props = FirebaseProperties.builder()
                .emulator(FirebaseEmulatorProperties.builder().firestoreHost("localhost:8080").build())
                .build();

        var app = FirebaseApp.initializeApp(factory.create(props), "firestore-emulator-no-project");

        assertThat(ImplFirebaseTrampolines.getFirestoreOptions(app).getEmulatorHost()).isEqualTo("localhost:8080");
    }

    @Test
    void noEmulatorHostsKeepProductionEndpoints() {
        var props = FirebaseProperties.builder()
                .db(FirebaseDatabaseProperties.builder().url("https://project.firebaseio.com").build())
                .build();
        var app = FirebaseApp.initializeApp(factory.create(props), "no-emulator");

        assertThat(app.getOptions().getDatabaseUrl()).isEqualTo("https://project.firebaseio.com");
        assertThat(ImplFirebaseTrampolines.getFirestoreOptions(app)).isNull();
    }

    @Test
    void emulatorHostsBindFromProperties() {
        var source = new MapConfigurationPropertySource(Map.of(
                "app.emulator.database-host", "127.0.0.1:9000",
                "app.emulator.firestore-host", "127.0.0.1:8080"
        ));

        var props = new Binder(source).bind("app", FirebaseProperties.class).get();

        assertThat(props.getEmulator().getDatabaseHost()).isEqualTo("127.0.0.1:9000");
        assertThat(props.getEmulator().getFirestoreHost()).isEqualTo("127.0.0.1:8080");
    }

    @Test
    void connectionDetailsTakePrecedenceOverEmulatorProperties() {
        var details = new FirebaseEmulatorConnectionDetails() {
            @Override
            public String getDatabaseHost() {
                return "container:9000";
            }

            @Override
            public String getFirestoreHost() {
                return "container:8080";
            }
        };
        var props = FirebaseProperties.builder()
                .db(FirebaseDatabaseProperties.builder().url("https://project-default-rtdb.firebaseio.com").build())
                .emulator(FirebaseEmulatorProperties.builder()
                        .databaseHost("localhost:9000")
                        .firestoreHost("localhost:8080")
                        .build())
                .build();

        var app = FirebaseApp.initializeApp(
                new DefaultFirebaseOptionsFactory(p -> credentials, details).create(props), "connection-details");

        assertThat(app.getOptions().getDatabaseUrl()).isEqualTo("http://container:9000/?ns=project-default-rtdb");
        assertThat(ImplFirebaseTrampolines.getFirestoreOptions(app).getEmulatorHost()).isEqualTo("container:8080");
    }

    @Test
    void connectionDetailsWithoutHostsKeepEmulatorProperties() {
        var props = FirebaseProperties.builder()
                .emulator(FirebaseEmulatorProperties.builder().firestoreHost("localhost:8080").build())
                .build();

        var app = FirebaseApp.initializeApp(
                new DefaultFirebaseOptionsFactory(p -> credentials, new FirebaseEmulatorConnectionDetails() {
                }).create(props), "empty-connection-details");

        assertThat(app.getOptions().getDatabaseUrl()).isNull();
        assertThat(ImplFirebaseTrampolines.getFirestoreOptions(app).getEmulatorHost()).isEqualTo("localhost:8080");
    }
}
