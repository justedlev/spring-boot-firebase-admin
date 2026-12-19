package io.github.justedlev.firebase;

import com.google.firebase.FirebaseApp;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.autoconfigure.FirebaseResourceServerAutoConfiguration;
import io.github.justedlev.firebase.config.FirebaseTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class FirebaseResourceServerAutoConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    FirebaseAutoConfiguration.class,
                    FirebaseResourceServerAutoConfiguration.class
            ))
            .withUserConfiguration(FirebaseTestConfiguration.class);

    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void disabledByDefault() {
        runner.withPropertyValues("firebase.apps.default.project-id=demo-project")
                .run(context -> assertThat(context).hasNotFailed().doesNotHaveBean(JwtDecoder.class));
    }

    @Test
    void usesDefaultAppProjectId() {
        runner.withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.apps.default.project-id=demo-project"
                )
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class).hasBean("firebaseJwtDecoder"));
    }

    @Test
    void worksWithoutAnyFirebaseApp() {
        runner.withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(JwtDecoder.class);
                    assertThat(context).doesNotHaveBean(FirebaseApp.class);
                });
    }

    @Test
    void failsWithoutProjectId() {
        runner.withPropertyValues("firebase.resource-server.enabled=true")
                .run(context -> assertThat(context).getFailure()
                        .rootCause()
                        .hasMessageContaining("firebase.resource-server.project-id"));
    }

    @Test
    void worksWithoutFirebaseAutoConfiguration() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseResourceServerAutoConfiguration.class))
                .withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class));
    }

    @Test
    void failsWithoutProjectIdOrFirebaseAutoConfiguration() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseResourceServerAutoConfiguration.class))
                .withPropertyValues("firebase.resource-server.enabled=true")
                .run(context -> assertThat(context).getFailure()
                        .rootCause()
                        .hasMessageContaining("firebase.resource-server.project-id"));
    }

    @Test
    void checkRevokedRequiresFirebaseAuth() {
        runner.withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.check-revoked=true",
                        "firebase.apps.default.project-id=demo-project"
                )
                .run(context -> assertThat(context).getFailure()
                        .rootCause()
                        .hasMessageContaining("firebase.apps.default.auth.enabled=true"));
    }

    @Test
    void checkRevokedWithFirebaseAuth() {
        runner.withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.check-revoked=true",
                        "firebase.apps.default.project-id=demo-project",
                        "firebase.apps.default.auth.enabled=true"
                )
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class));
    }

    @Test
    void backsOffWhenFirebaseDisabled() {
        runner.withPropertyValues(
                        "firebase.enabled=false",
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> assertThat(context).doesNotHaveBean(JwtDecoder.class));
    }

    @Test
    void backsOffWithoutSpringSecurityJose() {
        runner.withClassLoader(new FilteredClassLoader(NimbusJwtDecoder.class))
                .withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> assertThat(context).hasNotFailed().doesNotHaveBean("firebaseJwtDecoder"));
    }

    @Test
    void backsOffForUserDecoder() {
        runner.withUserConfiguration(UserDecoderConfiguration.class)
                .withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class).hasBean("userJwtDecoder"));
    }

    @Test
    void takesPrecedenceOverSpringBootDecoder() {
        runner.withConfiguration(AutoConfigurations.of(OAuth2ResourceServerAutoConfiguration.class))
                .withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project",
                        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=https://example.com/jwks"
                )
                .run(context -> assertThat(context).hasSingleBean(JwtDecoder.class).hasBean("firebaseJwtDecoder"));
    }

    @Test
    void securesServletApplicationsByDefault() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        FirebaseAutoConfiguration.class,
                        FirebaseResourceServerAutoConfiguration.class,
                        SecurityAutoConfiguration.class,
                        ServletWebSecurityAutoConfiguration.class,
                        OAuth2ResourceServerAutoConfiguration.class,
                        OAuth2ResourceServerWebSecurityAutoConfiguration.class
                ))
                .withPropertyValues(
                        "firebase.resource-server.enabled=true",
                        "firebase.resource-server.project-id=demo-project"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(SecurityFilterChain.class);
                    assertThat(context).hasBean("jwtSecurityFilterChain");
                });
    }

    @Configuration(proxyBeanMethods = false)
    static class UserDecoderConfiguration {
        @Bean
        JwtDecoder userJwtDecoder() {
            return mock(JwtDecoder.class);
        }
    }
}
