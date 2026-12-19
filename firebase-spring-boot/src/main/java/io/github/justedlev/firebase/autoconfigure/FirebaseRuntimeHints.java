package io.github.justedlev.firebase.autoconfigure;

import com.google.api.client.util.Key;
import io.github.justedlev.firebase.FirebaseAuthProperties;
import io.github.justedlev.firebase.FirebaseDatabaseProperties;
import io.github.justedlev.firebase.FirebaseMessagingProperties;
import io.github.justedlev.firebase.FirestoreProperties;
import io.github.justedlev.firebase.StorageProperties;
import org.jspecify.annotations.Nullable;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.boot.context.properties.bind.BindableRuntimeHintsRegistrar;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;
import org.springframework.util.ClassUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * GraalVM native-image hints that neither Spring Boot nor the libraries this starter uses provide.
 * <ul>
 *     <li>Binding of the per-service properties nested in {@code FirebaseProperties}: Spring Boot registers
 *     binding hints for nested properties only when their type is an inner class, so it stops at
 *     {@code FirebaseProperties}.</li>
 *     <li>The Firebase Admin SDK, which ships no native-image metadata and has none in the GraalVM
 *     reachability metadata repository: its {@code admin_sdk.properties} resource, without which every
 *     request to Firebase fails, and its JSON model classes, which the Google HTTP client reads and writes
 *     reflectively through their {@link Key @Key} fields.</li>
 * </ul>
 * The Google Auth, Google HTTP client, Firestore, gRPC and Cloud Storage libraries ship their own metadata.
 */
class FirebaseRuntimeHints implements RuntimeHintsRegistrar {
    private static final String FIREBASE_ADMIN_CLASSES = "classpath*:com/google/firebase/**/*.class";
    private static final String FIREBASE_ADMIN_VERSION_RESOURCE = "admin_sdk.properties";
    /**
     * What the Google HTTP client uses: the no-arg constructor, the {@code @Key} fields and their setters.
     */
    static final MemberCategory[] JSON_MODEL_MEMBER_CATEGORIES = {
            MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
            MemberCategory.ACCESS_DECLARED_FIELDS,
            MemberCategory.INVOKE_DECLARED_METHODS
    };

    @Override
    public void registerHints(RuntimeHints hints, @Nullable ClassLoader classLoader) {
        BindableRuntimeHintsRegistrar.forTypes(
                FirebaseAuthProperties.class,
                FirebaseDatabaseProperties.class,
                FirebaseMessagingProperties.class,
                StorageProperties.class,
                FirestoreProperties.class
        ).registerHints(hints, classLoader);
        hints.resources().registerPattern(FIREBASE_ADMIN_VERSION_RESOURCE);
        firebaseAdminJsonModels(classLoader)
                .forEach(type -> hints.reflection().registerType(type, JSON_MODEL_MEMBER_CATEGORIES));
    }

    /**
     * Finds the Firebase Admin SDK classes that declare {@link Key @Key} fields. They are looked up at build
     * time rather than listed, so the hints follow Firebase Admin SDK upgrades.
     */
    static List<Class<?>> firebaseAdminJsonModels(@Nullable ClassLoader classLoader) {
        var resolver = new PathMatchingResourcePatternResolver(classLoader);
        var metadataReaderFactory = new SimpleMetadataReaderFactory(resolver);
        var models = new ArrayList<Class<?>>();
        try {
            for (var resource : resolver.getResources(FIREBASE_ADMIN_CLASSES)) {
                var className = metadataReaderFactory.getMetadataReader(resource).getClassMetadata().getClassName();
                var type = loadWithoutInitializing(className, classLoader);
                if (type != null && hasKeyField(type)) {
                    models.add(type);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to scan the Firebase Admin SDK classes", e);
        }
        return models;
    }

    private static @Nullable Class<?> loadWithoutInitializing(String className, @Nullable ClassLoader classLoader) {
        try {
            return ClassUtils.forName(className, classLoader);
        } catch (ClassNotFoundException | LinkageError e) {
            // depends on an optional library that is not on the classpath, so the application cannot use it
            return null;
        }
    }

    private static boolean hasKeyField(Class<?> type) {
        try {
            return Arrays.stream(type.getDeclaredFields()).anyMatch(field -> field.isAnnotationPresent(Key.class));
        } catch (LinkageError e) {
            // a field type comes from an optional library that is not on the classpath
            return false;
        }
    }
}
