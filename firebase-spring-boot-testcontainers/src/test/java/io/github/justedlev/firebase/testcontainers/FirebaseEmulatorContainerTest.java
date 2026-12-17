package io.github.justedlev.firebase.testcontainers;

import org.junit.jupiter.api.Test;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Checks the container configuration without starting Docker.
 */
class FirebaseEmulatorContainerTest {
    @Test
    void exposesEmulatorPortsForDefaultProject() {
        try (var container = new FirebaseEmulatorContainer()) {
            assertThat(container.getExposedPorts()).containsExactlyInAnyOrder(9099, 9000, 8080);
            assertThat(container.getProjectId()).isEqualTo("demo-project");
        }
    }

    @Test
    void startsTheEmulatorsForTheProject() {
        try (var container = new FirebaseEmulatorContainer().withProjectId("demo-other")) {
            container.configure();

            assertThat(container.getCommandParts()).containsExactly(
                    "firebase", "emulators:start", "--project", "demo-other", "--only", "auth,database,firestore");
            assertThat(container.getWorkingDirectory()).isEqualTo("/home/node");
        }
    }

    @Test
    void firebaseJsonListensOnAllInterfacesWithoutRules() {
        try (var container = new FirebaseEmulatorContainer()) {
            var json = container.firebaseJson();

            assertThat(json)
                    .contains("\"singleProjectMode\": false")
                    .contains("\"auth\": { \"host\": \"0.0.0.0\", \"port\": 9099 }")
                    .contains("\"database\": { \"host\": \"0.0.0.0\", \"port\": 9000 }")
                    .contains("\"firestore\": { \"host\": \"0.0.0.0\", \"port\": 8080 }")
                    .doesNotContain("rules");
        }
    }

    @Test
    void rulesAreReferencedFromFirebaseJson() {
        try (var container = new FirebaseEmulatorContainer()
                .withDatabaseRules("{\"rules\":{}}")
                .withFirestoreRules("rules_version = '2';")) {
            assertThat(container.firebaseJson())
                    .contains("\"database\": { \"rules\": \"database.rules.json\" }")
                    .contains("\"firestore\": { \"rules\": \"firestore.rules\" }");
        }
    }

    @Test
    void acceptsDeclaredSubstituteImage() {
        var image = DockerImageName.parse("registry.example.com/firebase-emulators:1")
                .asCompatibleSubstituteFor(FirebaseEmulatorContainer.DEFAULT_IMAGE_NAME);

        assertThatNoException().isThrownBy(() -> new FirebaseEmulatorContainer(image).close());
    }

    @Test
    void rejectsUndeclaredImage() {
        assertThatIllegalStateException().isThrownBy(() -> new FirebaseEmulatorContainer("node:22"));
    }
}
