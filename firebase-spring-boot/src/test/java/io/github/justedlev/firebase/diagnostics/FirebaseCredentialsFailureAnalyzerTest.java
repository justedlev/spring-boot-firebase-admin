package io.github.justedlev.firebase.diagnostics;

import io.github.justedlev.firebase.FirebaseCredentialsException;
import io.github.justedlev.firebase.FirebaseCredentialsException.Reason;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCreationException;

import java.io.FileNotFoundException;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseCredentialsFailureAnalyzerTest {
    private final FirebaseCredentialsFailureAnalyzer analyzer = new FirebaseCredentialsFailureAnalyzer();

    @Test
    void whenResourceNotFound_thenDescribesLocationAndBean() {
        var cause = new FirebaseCredentialsException("failed", Reason.RESOURCE_NOT_FOUND, "classpath:missing.json",
                new FileNotFoundException("missing"));

        var analysis = analyzer.analyze(new BeanCreationException("analyticsFirebaseApp", "failed", cause));

        assertThat(analysis).isNotNull();
        assertThat(analysis.getDescription())
                .contains("'classpath:missing.json'", "bean 'analyticsFirebaseApp'", "does not exist");
        assertThat(analysis.getAction()).contains("firebase.apps.<app>.credentials");
        assertThat(analysis.getCause()).isSameAs(cause);
    }

    @Test
    void whenResourceInvalid_thenDescribesUnderlyingError() {
        var cause = new FirebaseCredentialsException("failed", Reason.RESOURCE_INVALID, "file:/etc/firebase.json",
                new IOException("'type' field not specified"));

        var analysis = analyzer.analyze(cause);

        assertThat(analysis).isNotNull();
        assertThat(analysis.getDescription()).contains("'file:/etc/firebase.json'", "'type' field not specified");
        assertThat(analysis.getAction()).contains("firebase.apps.<app>.credentials");
    }

    @Test
    void whenApplicationDefaultUnavailable_thenSuggestsCredentialsProperty() {
        var cause = new FirebaseCredentialsException("failed", Reason.APPLICATION_DEFAULT_UNAVAILABLE, null,
                new IOException("not found"));
        var root = new BeanCreationException("defaultFirebaseAuth", "failed",
                new BeanCreationException("defaultFirebaseApp", "failed", cause));

        var analysis = analyzer.analyze(root);

        assertThat(analysis).isNotNull();
        assertThat(analysis.getDescription())
                .contains("Application Default Credentials are unavailable", "bean 'defaultFirebaseApp'");
        assertThat(analysis.getAction()).contains("firebase.apps.<app>.credentials", "GOOGLE_APPLICATION_CREDENTIALS");
    }

    @Test
    void whenOtherFailure_thenNoAnalysis() {
        assertThat(analyzer.analyze(new IllegalStateException("other"))).isNull();
    }
}
