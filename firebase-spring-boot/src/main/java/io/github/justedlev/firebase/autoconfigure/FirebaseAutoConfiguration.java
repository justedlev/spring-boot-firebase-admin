package io.github.justedlev.firebase.autoconfigure;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.multitenancy.TenantManager;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.cloud.StorageClient;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.projectmanagement.FirebaseProjectManagement;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import io.github.justedlev.firebase.DefaultFirebaseCredentialsFactory;
import io.github.justedlev.firebase.DefaultFirebaseOptionsFactory;
import io.github.justedlev.firebase.FirebaseCredentialsFactory;
import io.github.justedlev.firebase.FirebaseEmulatorConnectionDetails;
import io.github.justedlev.firebase.FirebaseOptionsFactory;
import io.github.justedlev.firebase.config.FirebaseAppFactoryBean;
import io.github.justedlev.firebase.config.FirebaseAppsBeanDefinitionRegistryPostProcessor;
import io.github.justedlev.firebase.config.FirebaseConfigurationProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ResourceLoader;

import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.PREFIX;

@AutoConfiguration
@ConditionalOnBooleanProperty(prefix = PREFIX, value = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(FirebaseConfigurationProperties.class)
@ImportRuntimeHints(FirebaseRuntimeHints.class)
public class FirebaseAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public FirebaseCredentialsFactory defaultFirebaseCredentialsFactory(ResourceLoader resourceLoader) {
        return new DefaultFirebaseCredentialsFactory(resourceLoader);
    }

    @Bean
    FirebaseAuthEmulatorHostRegistrar firebaseAuthEmulatorHostRegistrar(
            ObjectProvider<FirebaseEmulatorConnectionDetails> emulatorConnectionDetails) {
        return new FirebaseAuthEmulatorHostRegistrar(emulatorConnectionDetails.getIfAvailable());
    }

    /**
     * Takes the {@link FirebaseAuthEmulatorHostRegistrar} so that the Authentication emulator host is in place before
     * any app is created.
     */
    @Bean
    @ConditionalOnMissingBean
    public FirebaseOptionsFactory defaultFirebaseOptionsFactory(
            FirebaseCredentialsFactory credentialsFactory,
            ObjectProvider<FirebaseEmulatorConnectionDetails> emulatorConnectionDetails,
            FirebaseAuthEmulatorHostRegistrar authEmulatorHostRegistrar) {
        return new DefaultFirebaseOptionsFactory(credentialsFactory, emulatorConnectionDetails.getIfAvailable());
    }

    @Bean
    @ConditionalOnFirebaseAppsProperties
    public static BeanDefinitionRegistryPostProcessor firebaseAppsPostProcessor() {
        return new FirebaseAppsBeanDefinitionRegistryPostProcessor();
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean(FirebaseApp.class)
    @Conditional(DefaultFirebaseAppConfiguredCondition.class)
    public FirebaseAppFactoryBean defaultFirebaseApp(FirebaseOptionsFactory optionsFactory,
                                                     FirebaseConfigurationProperties properties) {
        var props = properties.getDefaultApp();
        return new FirebaseAppFactoryBean(props.getName(), props, () -> optionsFactory.create(props));
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.db", value = "enabled", matchIfMissing = true)
    @ConditionalOnDefaultFirebaseAppText("db.url")
    public FirebaseDatabase defaultFirebaseDatabase(FirebaseApp firebaseApp) {
        return FirebaseDatabase.getInstance(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.auth", value = "enabled")
    public FirebaseAuth defaultFirebaseAuth(FirebaseApp firebaseApp) {
        return FirebaseAuth.getInstance(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.messaging", value = "enabled")
    public FirebaseMessaging defaultFirebaseMessaging(FirebaseApp firebaseApp) {
        return FirebaseMessaging.getInstance(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.storage", value = "enabled", matchIfMissing = true)
    @ConditionalOnDefaultFirebaseAppText("storage.bucket")
    public StorageClient defaultStorageClient(FirebaseApp firebaseApp) {
        return StorageClient.getInstance(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.firestore", value = "enabled")
    public Firestore defaultFirestore(FirebaseApp firebaseApp) {
        return FirestoreClient.getFirestore(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.auth.tenant-manager", value = "enabled")
    public TenantManager defaultTenantManager(FirebaseApp firebaseApp) {
        return FirebaseAuth.getInstance(firebaseApp).getTenantManager();
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.remote-config", value = "enabled")
    public FirebaseRemoteConfig defaultFirebaseRemoteConfig(FirebaseApp firebaseApp) {
        return FirebaseRemoteConfig.getInstance(firebaseApp);
    }

    @Bean
    @Primary
    @ConditionalOnSingleCandidate(FirebaseApp.class)
    @ConditionalOnBooleanProperty(prefix = PREFIX + ".apps.default.project-management", value = "enabled")
    public FirebaseProjectManagement defaultFirebaseProjectManagement(FirebaseApp firebaseApp) {
        return FirebaseProjectManagement.getInstance(firebaseApp);
    }
}
