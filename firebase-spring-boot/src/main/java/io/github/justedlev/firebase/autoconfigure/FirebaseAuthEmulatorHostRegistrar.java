package io.github.justedlev.firebase.autoconfigure;

import com.google.firebase.internal.FirebaseProcessEnvironment;
import io.github.justedlev.firebase.FirebaseEmulatorConnectionDetails;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.StringUtils;

/**
 * Points the Admin SDK at the Authentication emulator of the {@link FirebaseEmulatorConnectionDetails} while the
 * application context is open.
 * <p>
 * The SDK reads {@code FIREBASE_AUTH_EMULATOR_HOST} only through {@link FirebaseProcessEnvironment}, whose overrides
 * apply to the whole JVM, so this affects every {@code FirebaseAuth} instance, including ones the starter did not
 * create. The override is removed when the context closes, unless something else replaced it in the meantime.
 */
final class FirebaseAuthEmulatorHostRegistrar implements InitializingBean, DisposableBean {
    private static final String AUTH_EMULATOR_HOST = "FIREBASE_AUTH_EMULATOR_HOST";
    private static final Log log = LogFactory.getLog(FirebaseAuthEmulatorHostRegistrar.class);

    private final @Nullable String host;

    FirebaseAuthEmulatorHostRegistrar(@Nullable FirebaseEmulatorConnectionDetails connectionDetails) {
        this.host = connectionDetails != null ? connectionDetails.getAuthHost() : null;
    }

    @Override
    public void afterPropertiesSet() {
        if (StringUtils.hasText(host)) {
            log.info("Using the Firebase Authentication emulator at " + host + " for every FirebaseAuth in this JVM");
            FirebaseProcessEnvironment.setenv(AUTH_EMULATOR_HOST, host);
        }
    }

    @Override
    public void destroy() {
        if (StringUtils.hasText(host) && host.equals(FirebaseProcessEnvironment.getenv(AUTH_EMULATOR_HOST))) {
            // An empty override makes the SDK fall back to the real environment variable
            FirebaseProcessEnvironment.setenv(AUTH_EMULATOR_HOST, "");
        }
    }
}
