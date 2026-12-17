package io.github.justedlev.firebase.testcontainers;

import io.github.justedlev.firebase.FirebaseEmulatorConnectionDetails;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionSource;

/**
 * {@link ContainerConnectionDetailsFactory} that creates {@link FirebaseEmulatorConnectionDetails} from a
 * {@code @ServiceConnection}-annotated {@link FirebaseEmulatorContainer}.
 */
class FirebaseEmulatorContainerConnectionDetailsFactory
        extends ContainerConnectionDetailsFactory<FirebaseEmulatorContainer, FirebaseEmulatorConnectionDetails> {

    @Override
    protected FirebaseEmulatorConnectionDetails getContainerConnectionDetails(
            ContainerConnectionSource<FirebaseEmulatorContainer> source) {
        return new FirebaseEmulatorContainerConnectionDetails(source);
    }

    private static final class FirebaseEmulatorContainerConnectionDetails
            extends ContainerConnectionDetails<FirebaseEmulatorContainer>
            implements FirebaseEmulatorConnectionDetails {

        private FirebaseEmulatorContainerConnectionDetails(ContainerConnectionSource<FirebaseEmulatorContainer> source) {
            super(source);
        }

        @Override
        public String getAuthHost() {
            return getContainer().getAuthHost();
        }

        @Override
        public String getDatabaseHost() {
            return getContainer().getDatabaseHost();
        }

        @Override
        public String getFirestoreHost() {
            return getContainer().getFirestoreHost();
        }
    }
}
