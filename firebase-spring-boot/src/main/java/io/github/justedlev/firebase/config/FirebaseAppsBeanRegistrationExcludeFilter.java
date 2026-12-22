package io.github.justedlev.firebase.config;

import org.springframework.beans.factory.aot.BeanRegistrationExcludeFilter;
import org.springframework.beans.factory.support.RegisteredBean;

/**
 * Leaves the beans registered by {@link FirebaseAppsBeanDefinitionRegistryPostProcessor} out of
 * ahead-of-time processing. The post-processor itself is still processed, so it registers these beans
 * again when the optimized application context starts.
 */
class FirebaseAppsBeanRegistrationExcludeFilter implements BeanRegistrationExcludeFilter {
    @Override
    public boolean isExcludedFromAotProcessing(RegisteredBean registeredBean) {
        return registeredBean.getMergedBeanDefinition()
                .hasAttribute(FirebaseAppsBeanDefinitionRegistryPostProcessor.REGISTERED_BY_ATTRIBUTE);
    }
}
