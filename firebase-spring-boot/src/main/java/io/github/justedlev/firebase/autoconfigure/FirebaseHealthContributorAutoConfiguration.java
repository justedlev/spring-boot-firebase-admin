package io.github.justedlev.firebase.autoconfigure;

import com.google.firebase.FirebaseApp;
import io.github.justedlev.firebase.health.FirebaseHealthIndicator;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.health.autoconfigure.contributor.ConditionalOnEnabledHealthIndicator;
import org.springframework.boot.health.contributor.CompositeHealthContributor;
import org.springframework.boot.health.contributor.HealthContributor;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;

import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.PREFIX;

/**
 * Registers a {@code firebase} health contributor with one {@link FirebaseHealthIndicator} per
 * {@link FirebaseApp} bean, keyed by bean name. Disable it with {@code management.health.firebase.enabled=false}.
 */
@AutoConfiguration(after = FirebaseAutoConfiguration.class)
@ConditionalOnClass({HealthIndicator.class, ConditionalOnEnabledHealthIndicator.class})
@ConditionalOnBooleanProperty(prefix = PREFIX, value = "enabled", matchIfMissing = true)
@ConditionalOnEnabledHealthIndicator("firebase")
@Conditional(FirebaseHealthContributorAutoConfiguration.FirebaseAppAvailableCondition.class)
public class FirebaseHealthContributorAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(name = {"firebaseHealthIndicator", "firebaseHealthContributor"})
    public HealthContributor firebaseHealthContributor(ListableBeanFactory beanFactory) {
        return CompositeHealthContributor.fromMap(beanFactory.getBeansOfType(FirebaseApp.class),
                FirebaseHealthIndicator::new);
    }

    /**
     * Named apps are registered by a {@code BeanDefinitionRegistryPostProcessor} after auto-configuration
     * conditions are evaluated, so {@code @ConditionalOnBean} alone does not see them; the
     * {@code firebase.apps} properties are checked as well.
     */
    static class FirebaseAppAvailableCondition extends AnyNestedCondition {
        FirebaseAppAvailableCondition() {
            super(ConfigurationPhase.REGISTER_BEAN);
        }

        @ConditionalOnBean(FirebaseApp.class)
        static class FirebaseAppBean {
        }

        @ConditionalOnFirebaseAppsProperties(exclude = {})
        static class FirebaseAppsConfigured {
        }
    }
}
