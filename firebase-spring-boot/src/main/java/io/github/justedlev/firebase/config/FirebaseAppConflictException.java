package io.github.justedlev.firebase.config;

/**
 * Thrown when a Firebase app name is already in use by another open application context that configured it
 * with different properties.
 *
 * @see FirebaseAppFactoryBean
 */
public class FirebaseAppConflictException extends IllegalStateException {
    private final String appName;

    /**
     * @param appName the conflicting Firebase app name
     */
    public FirebaseAppConflictException(String appName) {
        super("FirebaseApp '" + appName + "' is already initialized by another application context with "
                + "different properties; give each configuration its own app name");
        this.appName = appName;
    }

    /**
     * Returns the conflicting Firebase app name.
     */
    public String getAppName() {
        return appName;
    }
}
