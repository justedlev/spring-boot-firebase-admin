package io.github.justedlev.firebase.config;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import io.github.justedlev.firebase.FirebaseProperties;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.SmartFactoryBean;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Creates a {@link FirebaseApp} on startup and deletes it when the application context closes.
 * <p>
 * Firebase keeps apps in a JVM-wide registry keyed by name, so two open application contexts cannot each
 * initialize an app with the same name. This happens, for example, when the Spring TestContext cache keeps
 * several test contexts open. Contexts that configure an app name with equal {@link FirebaseProperties}
 * therefore share one {@link FirebaseApp}, which is deleted when the last of them closes. Configuring an app
 * name with different properties while it is in use fails. Properties are compared, not the resulting
 * {@link FirebaseOptions}, so contexts that customize the {@code FirebaseOptionsFactory} differently must
 * not share an app name.
 */
public final class FirebaseAppFactoryBean implements SmartFactoryBean<FirebaseApp>, DisposableBean {
    private static final Map<String, Lease> LEASES = new HashMap<>();

    private final String name;
    private final FirebaseProperties properties;
    private final Supplier<FirebaseOptions> options;
    private @Nullable FirebaseApp app;

    /**
     * @param name       the Firebase app name
     * @param properties the properties the app is configured from, used to decide whether it can be shared
     * @param options    creates the options when the app is not initialized yet
     */
    public FirebaseAppFactoryBean(String name, FirebaseProperties properties, Supplier<FirebaseOptions> options) {
        this.name = Objects.requireNonNull(name, "name");
        this.properties = Objects.requireNonNull(properties, "properties");
        this.options = Objects.requireNonNull(options, "options");
    }

    @Override
    public synchronized FirebaseApp getObject() {
        if (app == null) {
            app = acquire(name, properties, options);
        }
        return app;
    }

    @Override
    public Class<?> getObjectType() {
        return FirebaseApp.class;
    }

    /**
     * Initializes the app on startup, as a plain {@link FirebaseApp} bean would be, so configuration errors
     * fail the context instead of the first use.
     */
    @Override
    public boolean isEagerInit() {
        return true;
    }

    @Override
    public synchronized void destroy() {
        if (app != null) {
            release(app);
            app = null;
        }
    }

    private static FirebaseApp acquire(String name, FirebaseProperties properties, Supplier<FirebaseOptions> options) {
        synchronized (LEASES) {
            var lease = LEASES.get(name);
            // the app may have been deleted outside Spring, e.g. FirebaseApp.getApps().forEach(FirebaseApp::delete)
            if (lease != null && FirebaseApp.getApps().contains(lease.app)) {
                if (!lease.properties.equals(properties)) {
                    throw new IllegalStateException("FirebaseApp '" + name + "' is already initialized by another "
                            + "application context with different properties; give each configuration its own app name");
                }
                lease.count++;
                return lease.app;
            }
            var app = FirebaseApp.initializeApp(options.get(), name);
            LEASES.put(name, new Lease(app, properties));
            return app;
        }
    }

    private static void release(FirebaseApp app) {
        synchronized (LEASES) {
            var lease = LEASES.get(app.getName());
            if (lease != null && lease.app == app) {
                if (--lease.count > 0) {
                    return;
                }
                LEASES.remove(app.getName());
            }
        }
        app.delete();
    }

    private static final class Lease {
        private final FirebaseApp app;
        private final FirebaseProperties properties;
        private int count = 1;

        private Lease(FirebaseApp app, FirebaseProperties properties) {
            this.app = app;
            this.properties = properties;
        }
    }
}
