package io.github.justedlev.firebase.config;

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
import io.github.justedlev.firebase.FirebaseOptionsFactory;
import io.github.justedlev.firebase.FirebaseProperties;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.DEFAULT_APP_NAME;

/**
 * Registers a {@link FirebaseApp} bean named {@code <key>FirebaseApp} for every entry under
 * {@code firebase.apps}, except {@code default}, along with its enabled service beans:
 * {@code <key>FirebaseAuth}, {@code <key>FirebaseDatabase}, {@code <key>FirebaseMessaging},
 * {@code <key>StorageClient}, {@code <key>Firestore}, {@code <key>TenantManager},
 * {@code <key>FirebaseRemoteConfig} and {@code <key>FirebaseProjectManagement}.
 * <p>
 * The {@link FirebaseOptionsFactory} is looked up only when an app bean is created, so the
 * factory (and anything it depends on) is still a regular bean, processed by all
 * {@link org.springframework.beans.factory.config.BeanPostProcessor BeanPostProcessors}.
 * <p>
 * The registered bean definitions use instance suppliers, which ahead-of-time processing cannot turn into
 * code. They are therefore marked with {@link #REGISTERED_BY_ATTRIBUTE} and left out of ahead-of-time
 * processing by {@link FirebaseAppsBeanRegistrationExcludeFilter}; in a native image this post-processor
 * registers them at runtime instead, from the runtime {@code firebase.apps} properties.
 */
public class FirebaseAppsBeanDefinitionRegistryPostProcessor
        implements BeanDefinitionRegistryPostProcessor, EnvironmentAware, BeanFactoryAware {
    /**
     * Attribute set on every bean definition this post-processor registers.
     */
    public static final String REGISTERED_BY_ATTRIBUTE =
            FirebaseAppsBeanDefinitionRegistryPostProcessor.class.getName() + ".registeredBy";
    private static final String BEAN_NAME_SUFFIX = FirebaseApp.class.getSimpleName();
    // set by the Aware callbacks, which Spring invokes before postProcessBeanDefinitionRegistry
    private @Nullable FirebaseConfigurationProperties properties;
    private @Nullable BeanFactory beanFactory;

    @Override
    public void setEnvironment(@NonNull Environment environment) {
        properties = Binder.get(environment)
                .bind(FirebaseConfigurationProperties.PREFIX, FirebaseConfigurationProperties.class)
                .orElseGet(FirebaseConfigurationProperties::new);
    }

    @Override
    public void setBeanFactory(@NonNull BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public void postProcessBeanDefinitionRegistry(@NonNull BeanDefinitionRegistry registry) throws BeansException {
        if (properties == null) {
            throw new IllegalStateException("Environment has not been set");
        }
        properties.getApps()
                .entrySet()
                .stream()
                .filter(Predicate.not(entry -> DEFAULT_APP_NAME.equals(entry.getKey())))
                .forEach(entry -> registerApp(registry, entry.getKey(), entry.getValue()));
    }

    private void registerApp(BeanDefinitionRegistry registry, String appKey, FirebaseProperties props) {
        var appBeanName = appKey + BEAN_NAME_SUFFIX;
        var appDefinition = BeanDefinitionBuilder.genericBeanDefinition(
                FirebaseAppFactoryBean.class,
                firebaseAppFactoryBeanSupplier(appKey, props)
        ).getBeanDefinition();
        appDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, FirebaseApp.class);
        appDefinition.setAttribute(REGISTERED_BY_ATTRIBUTE, Boolean.TRUE);
        registry.registerBeanDefinition(appBeanName, appDefinition);

        if (props.getAuth().isEnabled()) {
            registerService(registry, appKey, appBeanName, FirebaseAuth.class, FirebaseAuth::getInstance);
        }
        if (props.getDb().isEnabled() && StringUtils.hasText(props.getDb().getUrl())) {
            registerService(registry, appKey, appBeanName, FirebaseDatabase.class, FirebaseDatabase::getInstance);
        }
        if (props.getMessaging().isEnabled()) {
            registerService(registry, appKey, appBeanName, FirebaseMessaging.class, FirebaseMessaging::getInstance);
        }
        if (props.getStorage().isEnabled() && StringUtils.hasText(props.getStorage().getBucket())) {
            registerService(registry, appKey, appBeanName, StorageClient.class, StorageClient::getInstance);
        }
        if (props.getFirestore().isEnabled()) {
            registerService(registry, appKey, appBeanName, Firestore.class, FirestoreClient::getFirestore);
        }
        if (props.getAuth().getTenantManager().isEnabled()) {
            registerService(registry, appKey, appBeanName, TenantManager.class,
                    app -> FirebaseAuth.getInstance(app).getTenantManager());
        }
        if (props.getRemoteConfig().isEnabled()) {
            registerService(registry, appKey, appBeanName, FirebaseRemoteConfig.class, FirebaseRemoteConfig::getInstance);
        }
        if (props.getProjectManagement().isEnabled()) {
            registerService(registry, appKey, appBeanName, FirebaseProjectManagement.class,
                    FirebaseProjectManagement::getInstance);
        }
    }

    private <T> void registerService(BeanDefinitionRegistry registry, String appKey, String appBeanName,
                                     Class<T> type, Function<FirebaseApp, T> factory) {
        var definition = BeanDefinitionBuilder.genericBeanDefinition(
                type,
                () -> factory.apply(beanFactory().getBean(appBeanName, FirebaseApp.class))
        ).addDependsOn(appBeanName).getBeanDefinition();
        definition.setAttribute(REGISTERED_BY_ATTRIBUTE, Boolean.TRUE);
        registry.registerBeanDefinition(appKey + type.getSimpleName(), definition);
    }

    private Supplier<FirebaseAppFactoryBean> firebaseAppFactoryBeanSupplier(String appKey, FirebaseProperties props) {
        // Fall back to the map key as the Firebase app name when the user did not set an
        // explicit name; otherwise every unnamed app would inherit FirebaseApp.DEFAULT_APP_NAME
        // and collide on FirebaseApp.initializeApp.
        var name = FirebaseApp.DEFAULT_APP_NAME.equals(props.getName()) ? appKey : props.getName();
        return () -> new FirebaseAppFactoryBean(name, props,
                () -> beanFactory().getBean(FirebaseOptionsFactory.class).create(props));
    }

    private BeanFactory beanFactory() {
        if (beanFactory == null) {
            throw new IllegalStateException("BeanFactory has not been set");
        }
        return beanFactory;
    }
}
