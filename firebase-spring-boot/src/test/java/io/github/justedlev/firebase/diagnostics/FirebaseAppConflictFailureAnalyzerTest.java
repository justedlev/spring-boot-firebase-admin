package io.github.justedlev.firebase.diagnostics;

import io.github.justedlev.firebase.config.FirebaseAppConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanCreationException;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseAppConflictFailureAnalyzerTest {
    private final FirebaseAppConflictFailureAnalyzer analyzer = new FirebaseAppConflictFailureAnalyzer();

    @Test
    void whenAppNameConflicts_thenSuggestsDistinctName() {
        var cause = new FirebaseAppConflictException("analytics");

        var analysis = analyzer.analyze(new BeanCreationException("analyticsFirebaseApp", "failed", cause));

        assertThat(analysis).isNotNull();
        assertThat(analysis.getDescription()).contains("'analytics'", "different properties");
        assertThat(analysis.getAction()).contains("firebase.apps.<app>.name");
        assertThat(analysis.getCause()).isSameAs(cause);
    }

    @Test
    void whenOtherFailure_thenNoAnalysis() {
        assertThat(analyzer.analyze(new IllegalStateException("other"))).isNull();
    }
}
