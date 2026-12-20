package io.github.justedlev.firebase.config;

import com.google.firebase.FirebaseApp;
import io.github.justedlev.firebase.FirebaseOptionsFactory;
import io.github.justedlev.firebase.FirebaseProperties;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;

import java.util.function.Predicate;
import java.util.function.Supplier;

import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.DEFAULT_APP_NAME;

/**
 * Registers a {@link FirebaseApp} bean named {@code <key>FirebaseApp} for every entry under {@code firebase.apps},
 * except {@code default}.
 * <p>
 * The registered bean definitions use instance suppliers, which ahead-of-time processing cannot turn into
 * code. They are therefore marked with {@link #REGISTERED_BY_ATTRIBUTE} and left out of ahead-of-time
 * processing by {@link FirebaseAppsBeanRegistrationExcludeFilter}; in a native image this post-processor
 * registers them at runtime instead, from the runtime {@code firebase.apps} properties.
 */
@Setter
@RequiredArgsConstructor
public class FirebaseAppsBeanDefinitionRegistryPostProcessor implements BeanDefinitionRegistryPostProcessor, EnvironmentAware {
    /**
     * Attribute set on every bean definition this post-processor registers.
     */
    public static final String REGISTERED_BY_ATTRIBUTE =
            FirebaseAppsBeanDefinitionRegistryPostProcessor.class.getName() + ".registeredBy";
    private static final String BEAN_NAME_SUFFIX = FirebaseApp.class.getSimpleName();
    private final FirebaseOptionsFactory optionsFactory;
    private FirebaseConfigurationProperties properties;

    @Override
    public void setEnvironment(@NonNull Environment environment) {
        var binder = Binder.get(environment);
        var result = binder.bind(
                FirebaseConfigurationProperties.PREFIX,
                FirebaseConfigurationProperties.class
        );
        setProperties(result.get());
    }

    @Override
    public void postProcessBeanDefinitionRegistry(@NonNull BeanDefinitionRegistry registry) throws BeansException {
        properties.getApps()
                .entrySet()
                .stream()
                .filter(Predicate.not(entry -> DEFAULT_APP_NAME.equals(entry.getKey())))
                .forEach(entry -> {
                    var beanDefinition = BeanDefinitionBuilder.genericBeanDefinition(
                            FirebaseAppFactoryBean.class,
                            firebaseAppFactoryBeanSupplier(entry.getKey(), entry.getValue())
                    ).getBeanDefinition();
                    beanDefinition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, FirebaseApp.class);
                    beanDefinition.setAttribute(REGISTERED_BY_ATTRIBUTE, Boolean.TRUE);
                    registry.registerBeanDefinition(
                            entry.getKey() + BEAN_NAME_SUFFIX,
                            beanDefinition
                    );
                });
    }

    private Supplier<FirebaseAppFactoryBean> firebaseAppFactoryBeanSupplier(String appKey, FirebaseProperties props) {
        // Fall back to the map key as the Firebase app name when the user did not set an
        // explicit name; otherwise every unnamed app would inherit FirebaseApp.DEFAULT_APP_NAME
        // and collide on FirebaseApp.initializeApp.
        var name = FirebaseApp.DEFAULT_APP_NAME.equals(props.getName()) ? appKey : props.getName();
        return () -> new FirebaseAppFactoryBean(name, props, () -> optionsFactory.create(props));
    }
}
