package io.github.justedlev.firebase.testcontainers;

import io.github.justedlev.firebase.FirebaseEmulatorConnectionDetails;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionSource;
import org.testcontainers.containers.FirestoreEmulatorContainer;

/**
 * {@link ContainerConnectionDetailsFactory} that creates {@link FirebaseEmulatorConnectionDetails} with only a
 * Firestore host from a {@code @ServiceConnection}-annotated {@link FirestoreEmulatorContainer} of the Testcontainers
 * GCloud module, which runs Google's Cloud SDK emulator image.
 */
class FirestoreEmulatorContainerConnectionDetailsFactory
        extends ContainerConnectionDetailsFactory<FirestoreEmulatorContainer, FirebaseEmulatorConnectionDetails> {

    FirestoreEmulatorContainerConnectionDetailsFactory() {
        // testcontainers-gcloud is an optional dependency
        super(ANY_CONNECTION_NAME, "org.testcontainers.containers.FirestoreEmulatorContainer");
    }

    @Override
    protected FirebaseEmulatorConnectionDetails getContainerConnectionDetails(
            ContainerConnectionSource<FirestoreEmulatorContainer> source) {
        return new FirestoreEmulatorContainerConnectionDetails(source);
    }

    private static final class FirestoreEmulatorContainerConnectionDetails
            extends ContainerConnectionDetails<FirestoreEmulatorContainer>
            implements FirebaseEmulatorConnectionDetails {

        private FirestoreEmulatorContainerConnectionDetails(ContainerConnectionSource<FirestoreEmulatorContainer> source) {
            super(source);
        }

        @Override
        public String getFirestoreHost() {
            return getContainer().getEmulatorEndpoint();
        }
    }
}
