package io.github.justedlev.firebase.sample;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import io.github.justedlev.firebase.FirebaseCredentialsFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Replaces Application Default Credentials when running against the Firebase Emulator Suite.
 * <p>
 * The emulators treat the {@code owner} token as an admin, which bypasses the deny-all security rules in
 * {@code emulator/}, just like a service account bypasses rules in production.
 */
@Configuration(proxyBeanMethods = false)
@Profile("emulator")
class EmulatorConfiguration {
    @Bean
    FirebaseCredentialsFactory emulatorCredentialsFactory() {
        return properties -> GoogleCredentials.create(
                new AccessToken("owner", Date.from(Instant.now().plus(Duration.ofDays(1)))));
    }
}
