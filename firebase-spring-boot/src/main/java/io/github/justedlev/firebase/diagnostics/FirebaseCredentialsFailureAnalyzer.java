package io.github.justedlev.firebase.diagnostics;

import io.github.justedlev.firebase.FirebaseCredentialsException;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/**
 * Explains a {@link FirebaseCredentialsException}: a missing or invalid credentials resource, or unavailable
 * Application Default Credentials.
 */
class FirebaseCredentialsFailureAnalyzer extends AbstractFailureAnalyzer<FirebaseCredentialsException> {
    private static final String PROPERTY = "firebase.apps.<app>.credentials";

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, FirebaseCredentialsException cause) {
        var bean = failedBean(rootFailure);
        return switch (cause.getReason()) {
            case RESOURCE_NOT_FOUND -> new FailureAnalysis(
                    "The Firebase credentials resource '" + cause.getLocation() + "'" + bean + " does not exist.",
                    "Set '" + PROPERTY + "' to the location of an existing credentials JSON file, for example "
                            + "'classpath:firebase.json' or 'file:/etc/firebase.json', or remove it to use "
                            + "Application Default Credentials.",
                    cause);
            case RESOURCE_INVALID -> new FailureAnalysis(
                    "The Firebase credentials resource '" + cause.getLocation() + "'" + bean
                            + " could not be loaded: " + causeMessage(cause),
                    "Make sure '" + PROPERTY + "' points to a valid service account or user credentials JSON file.",
                    cause);
            case APPLICATION_DEFAULT_UNAVAILABLE -> new FailureAnalysis(
                    "No Firebase credentials are configured" + bean
                            + " and Application Default Credentials are unavailable.",
                    "Set '" + PROPERTY + "' to the location of a credentials JSON file, for example "
                            + "'file:/etc/firebase.json', or set up Application Default Credentials, for example "
                            + "with the GOOGLE_APPLICATION_CREDENTIALS environment variable.",
                    cause);
        };
    }

    /**
     * Names the innermost bean whose creation failed, which is the Firebase app bean rather than a service
     * bean that depends on it.
     */
    private static String failedBean(Throwable rootFailure) {
        String beanName = null;
        for (var t = rootFailure; t != null; t = t.getCause()) {
            if (t instanceof BeanCreationException e && e.getBeanName() != null) {
                beanName = e.getBeanName();
            }
        }
        return beanName == null ? "" : " (bean '" + beanName + "')";
    }

    private static String causeMessage(Throwable cause) {
        var nested = cause.getCause() != null ? cause.getCause() : cause;
        return nested.getMessage() != null ? nested.getMessage() : nested.getClass().getName();
    }
}
