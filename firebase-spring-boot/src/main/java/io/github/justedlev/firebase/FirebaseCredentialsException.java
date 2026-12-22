package io.github.justedlev.firebase;

import org.springframework.lang.Nullable;

/**
 * Thrown when the Google credentials of a Firebase app cannot be loaded.
 *
 * @see DefaultFirebaseCredentialsFactory
 */
public class FirebaseCredentialsException extends IllegalStateException {
    private final Reason reason;
    private final @Nullable String location;

    /**
     * @param message  the detail message
     * @param reason   why the credentials could not be loaded
     * @param location the configured credentials location, or {@code null} when Application Default
     *                 Credentials were requested
     * @param cause    the underlying failure
     */
    public FirebaseCredentialsException(String message, Reason reason, @Nullable String location,
                                        @Nullable Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.location = location;
    }

    /**
     * Returns why the credentials could not be loaded.
     */
    public Reason getReason() {
        return reason;
    }

    /**
     * Returns the configured credentials location, or {@code null} when Application Default Credentials were
     * requested.
     */
    public @Nullable String getLocation() {
        return location;
    }

    /**
     * Why the credentials could not be loaded.
     */
    public enum Reason {
        /**
         * The configured credentials resource does not exist.
         */
        RESOURCE_NOT_FOUND,
        /**
         * The configured credentials resource exists but could not be read or parsed.
         */
        RESOURCE_INVALID,
        /**
         * No credentials location is configured and Application Default Credentials are unavailable.
         */
        APPLICATION_DEFAULT_UNAVAILABLE
    }
}
