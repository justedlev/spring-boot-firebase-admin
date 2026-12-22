package io.github.justedlev.firebase.diagnostics;

import com.google.firebase.FirebaseApp;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@ExtendWith(OutputCaptureExtension.class)
class FirebaseFailureAnalysisTest {
    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void whenCredentialsResourceMissing_thenStartupFailureIsAnalyzed(CapturedOutput output) {
        var application = new SpringApplicationBuilder(TestApplication.class)
                .web(WebApplicationType.NONE);

        // a command-line argument, so it overrides the application.yaml shipped in the library jar
        assertThatExceptionOfType(Exception.class).isThrownBy(
                () -> application.run("--firebase.apps.default.credentials=classpath:missing-credentials.json"));

        assertThat(output)
                .contains("APPLICATION FAILED TO START")
                .contains("The Firebase credentials resource 'classpath:missing-credentials.json' "
                        + "(bean 'defaultFirebaseApp') does not exist.")
                .contains("Set 'firebase.apps.<app>.credentials'");
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration(FirebaseAutoConfiguration.class)
    static class TestApplication {
    }
}
