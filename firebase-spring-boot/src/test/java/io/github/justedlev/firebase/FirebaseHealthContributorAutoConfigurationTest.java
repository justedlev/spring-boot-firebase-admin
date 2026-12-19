package io.github.justedlev.firebase;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.autoconfigure.FirebaseHealthContributorAutoConfiguration;
import io.github.justedlev.firebase.config.FirebaseTestConfiguration;
import io.github.justedlev.firebase.health.FirebaseHealthIndicator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.health.contributor.CompositeHealthContributor;
import org.springframework.boot.health.contributor.HealthContributor;
import org.springframework.boot.health.contributor.HealthContributors;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseHealthContributorAutoConfigurationTest {
    private static final String CONTRIBUTOR = "firebaseHealthContributor";

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    FirebaseAutoConfiguration.class,
                    FirebaseHealthContributorAutoConfiguration.class
            ))
            .withUserConfiguration(FirebaseTestConfiguration.class);

    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    @DisabledIfEnvironmentVariable(named = "FIREBASE_AUTH_EMULATOR_HOST", matches = ".+", disabledReason = "the SDK uses emulator credentials")
    void defaultApp_registersCompositeWithOneIndicator() {
        runner.withPropertyValues("firebase.apps.default.project-id=default-project")
                .run(context -> {
                    var contributor = context.getBean(CONTRIBUTOR, HealthContributor.class);

                    assertThat(contributor).isInstanceOf(CompositeHealthContributor.class);
                    assertThat(names((CompositeHealthContributor) contributor)).containsExactly("defaultFirebaseApp");
                    var composite = (CompositeHealthContributor) contributor;
                    assertThat(composite.getContributor("defaultFirebaseApp")).isInstanceOf(FirebaseHealthIndicator.class);
                    // the test credentials cannot obtain a token
                    assertThat(status(composite, "defaultFirebaseApp")).isEqualTo(Status.DOWN);
                });
    }

    @Test
    void multipleApps_registerOneIndicatorPerApp() {
        runner.withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app2.project-id=app2-project"
                )
                .run(context -> {
                    var contributor = context.getBean(CONTRIBUTOR, CompositeHealthContributor.class);

                    assertThat(names(contributor))
                            .containsExactlyInAnyOrder("defaultFirebaseApp", "app1FirebaseApp", "app2FirebaseApp");
                });
    }

    @Test
    void namedAppsOnly_registerContributor() {
        runner.withPropertyValues("firebase.apps.app1.project-id=app1-project")
                .run(context -> {
                    var contributor = context.getBean(CONTRIBUTOR, CompositeHealthContributor.class);

                    assertThat(names(contributor)).containsExactly("app1FirebaseApp");
                });
    }

    @Test
    void userDefinedApp_reportsUp() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseHealthContributorAutoConfiguration.class))
                .withUserConfiguration(UserFirebaseAppConfiguration.class)
                .run(context -> {
                    var contributor = context.getBean(CONTRIBUTOR, CompositeHealthContributor.class);

                    assertThat(status(contributor, "customFirebaseApp")).isEqualTo(Status.UP);
                });
    }

    @Test
    void noApps_noContributor() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(CONTRIBUTOR);
        });
    }

    @Test
    void disabledHealthIndicator_noContributor() {
        runner.withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "management.health.firebase.enabled=false"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).doesNotHaveBean(CONTRIBUTOR);
                });
    }

    @Test
    void healthIndicatorsDisabledByDefault_noContributor() {
        runner.withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "management.health.defaults.enabled=false"
                )
                .run(context -> assertThat(context).doesNotHaveBean(CONTRIBUTOR));
    }

    @Test
    void firebaseDisabled_noContributor() {
        runner.withPropertyValues(
                        "firebase.enabled=false",
                        "firebase.apps.default.project-id=default-project"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(CONTRIBUTOR);
                });
    }

    @Test
    void healthNotOnClasspath_noContributor() {
        runner.withClassLoader(new FilteredClassLoader(HealthIndicator.class))
                .withPropertyValues("firebase.apps.default.project-id=default-project")
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).doesNotHaveBean(CONTRIBUTOR);
                });
    }

    @Test
    void userDefinedContributor_backsOff() {
        runner.withUserConfiguration(CustomContributorConfiguration.class)
                .withPropertyValues("firebase.apps.default.project-id=default-project")
                .run(context -> assertThat(context.getBean(CONTRIBUTOR))
                        .isSameAs(context.getBean(CustomContributorConfiguration.class).contributor));
    }

    private static Iterable<String> names(HealthContributors contributors) {
        return contributors.stream().map(HealthContributors.Entry::name).toList();
    }

    private static Status status(HealthContributors contributors, String name) {
        var indicator = (HealthIndicator) Objects.requireNonNull(contributors.getContributor(name), name);
        return Objects.requireNonNull(indicator.health(), name).getStatus();
    }

    @Configuration(proxyBeanMethods = false)
    static class UserFirebaseAppConfiguration {
        @Bean(destroyMethod = "delete")
        FirebaseApp customFirebaseApp() {
            var token = new AccessToken("token", Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            var options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.create(token))
                    .setProjectId("custom-project")
                    .build();
            return FirebaseApp.initializeApp(options, "custom");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomContributorConfiguration {
        final HealthIndicator contributor = () -> org.springframework.boot.health.contributor.Health.up().build();

        @Bean
        HealthContributor firebaseHealthContributor() {
            return contributor;
        }
    }
}
