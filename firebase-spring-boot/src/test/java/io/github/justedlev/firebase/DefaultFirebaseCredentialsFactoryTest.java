package io.github.justedlev.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.UserCredentials;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import io.github.justedlev.firebase.FirebaseCredentialsException.Reason;
import org.springframework.core.io.DefaultResourceLoader;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class DefaultFirebaseCredentialsFactoryTest {
    private final DefaultFirebaseCredentialsFactory factory =
            new DefaultFirebaseCredentialsFactory(new DefaultResourceLoader());

    @Test
    void whenCredentialsLocationSet_thenLoadedFromResource() {
        var props = FirebaseProperties.builder().credentials("classpath:test-credentials.json").build();

        var credentials = factory.create(props);

        assertThat(credentials).isInstanceOf(UserCredentials.class);
        assertThat(((UserCredentials) credentials).getClientId()).isEqualTo("test-client-id");
    }

    @Test
    void whenCredentialsLocationMissing_thenFailsWithLocation() {
        var props = FirebaseProperties.builder().credentials("classpath:missing.json").build();

        assertThatExceptionOfType(FirebaseCredentialsException.class)
                .isThrownBy(() -> factory.create(props))
                .withMessageContaining("classpath:missing.json")
                .withCauseInstanceOf(IOException.class)
                .satisfies(e -> {
                    assertThat(e.getReason()).isEqualTo(Reason.RESOURCE_NOT_FOUND);
                    assertThat(e.getLocation()).isEqualTo("classpath:missing.json");
                });
    }

    @Test
    void whenCredentialsResourceInvalid_thenFailsWithInvalidReason() {
        var props = FirebaseProperties.builder().credentials("classpath:invalid-credentials.json").build();

        assertThatExceptionOfType(FirebaseCredentialsException.class)
                .isThrownBy(() -> factory.create(props))
                .withCauseInstanceOf(IOException.class)
                .satisfies(e -> assertThat(e.getReason()).isEqualTo(Reason.RESOURCE_INVALID));
    }

    @Test
    void whenApplicationDefaultUnavailable_thenFailsWithApplicationDefaultReason() {
        try (var mocked = Mockito.mockStatic(GoogleCredentials.class)) {
            mocked.when(GoogleCredentials::getApplicationDefault).thenThrow(new IOException("not found"));

            assertThatExceptionOfType(FirebaseCredentialsException.class)
                    .isThrownBy(() -> factory.create(new FirebaseProperties()))
                    .withCauseInstanceOf(IOException.class)
                    .satisfies(e -> {
                        assertThat(e.getReason()).isEqualTo(Reason.APPLICATION_DEFAULT_UNAVAILABLE);
                        assertThat(e.getLocation()).isNull();
                    });
        }
    }

    @Test
    void whenCredentialsNotSet_thenApplicationDefaultUsed() {
        var adc = GoogleCredentials.newBuilder().build();
        try (var mocked = Mockito.mockStatic(GoogleCredentials.class)) {
            mocked.when(GoogleCredentials::getApplicationDefault).thenReturn(adc);

            assertThat(factory.create(new FirebaseProperties())).isSameAs(adc);
        }
    }
}
