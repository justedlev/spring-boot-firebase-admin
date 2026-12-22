package io.github.justedlev.firebase.diagnostics;

import io.github.justedlev.firebase.config.FirebaseAppConflictException;
import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/**
 * Explains a {@link FirebaseAppConflictException}: the same Firebase app name configured with different
 * properties in two open application contexts.
 */
class FirebaseAppConflictFailureAnalyzer extends AbstractFailureAnalyzer<FirebaseAppConflictException> {
    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, FirebaseAppConflictException cause) {
        return new FailureAnalysis(
                "The Firebase app '" + cause.getAppName() + "' is already initialized by another open "
                        + "application context with different properties. Firebase app names are global to the JVM.",
                "Give each configuration its own app name with 'firebase.apps.<app>.name', or configure the app "
                        + "with the same properties in every application context that is open at the same time, "
                        + "such as cached test contexts.",
                cause);
    }
}
