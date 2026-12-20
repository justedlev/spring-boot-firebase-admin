package io.github.justedlev.firebase.it;

import io.github.justedlev.firebase.testcontainers.FirebaseEmulatorContainer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Base class for tests run by the {@code it} Maven profile against the Firebase Emulator Suite in Docker.
 * <p>
 * The container is started once and shared by every test class (and so by the cached application context); it is
 * removed when the JVM exits. Its deny-all security rules check that the starter's apps connect as emulator admins.
 */
@SpringBootTest(classes = EmulatorIntegrationTestApplication.class)
@ActiveProfiles("it")
abstract class AbstractEmulatorIT {
    @ServiceConnection
    static final FirebaseEmulatorContainer EMULATOR = new FirebaseEmulatorContainer()
            .withProjectId("demo-firebase-spring-boot")
            .withDatabaseRules(resource("database.rules.json"))
            .withFirestoreRules(resource("firestore.rules"));

    static {
        EMULATOR.start();
    }

    private static String resource(String name) {
        try {
            return new ClassPathResource(name).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
