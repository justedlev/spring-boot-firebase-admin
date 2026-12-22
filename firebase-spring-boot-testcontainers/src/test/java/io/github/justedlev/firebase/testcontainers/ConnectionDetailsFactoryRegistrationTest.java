package io.github.justedlev.firebase.testcontainers;

import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetailsFactory;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.core.io.support.SpringFactoriesLoader.FailureHandler;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectionDetailsFactoryRegistrationTest {
    @Test
    void factoriesAreRegistered() {
        // Spring Boot 3.5 also registers factories, such as the OTLP ones, whose dependencies are not on this
        // classpath; like Spring Boot's ConnectionDetailsFactories, skip those instead of failing
        var factories = SpringFactoriesLoader.forDefaultResourceLocation()
                .load(ConnectionDetailsFactory.class, FailureHandler.logging(LogFactory.getLog(getClass())));

        assertThat(factories)
                .hasAtLeastOneElementOfType(FirebaseEmulatorContainerConnectionDetailsFactory.class)
                .hasAtLeastOneElementOfType(FirestoreEmulatorContainerConnectionDetailsFactory.class);
    }
}
