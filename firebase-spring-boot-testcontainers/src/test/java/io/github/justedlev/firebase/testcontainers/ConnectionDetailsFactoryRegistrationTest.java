package io.github.justedlev.firebase.testcontainers;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetailsFactory;
import org.springframework.core.io.support.SpringFactoriesLoader;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectionDetailsFactoryRegistrationTest {
    @Test
    void factoriesAreRegistered() {
        var factories = SpringFactoriesLoader.forDefaultResourceLocation().load(ConnectionDetailsFactory.class);

        assertThat(factories)
                .hasAtLeastOneElementOfType(FirebaseEmulatorContainerConnectionDetailsFactory.class)
                .hasAtLeastOneElementOfType(FirestoreEmulatorContainerConnectionDetailsFactory.class);
    }
}
