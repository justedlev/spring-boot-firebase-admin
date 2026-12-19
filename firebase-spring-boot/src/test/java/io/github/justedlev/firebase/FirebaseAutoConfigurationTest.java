package io.github.justedlev.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.ImplFirebaseTrampolines;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.multitenancy.TenantManager;
import com.google.firebase.cloud.StorageClient;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.internal.FirebaseProcessEnvironment;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.projectmanagement.FirebaseProjectManagement;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.config.FirebaseAppConflictException;
import io.github.justedlev.firebase.config.FirebaseConfigurationProperties;
import io.github.justedlev.firebase.config.FirebaseTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseAutoConfigurationTest {
    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void withEnabled_defaultFirebaseApp() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).hasSingleBean(FirebaseConfigurationProperties.class);
                });
    }

    @Test
    void withEnabled_multiFirebaseApp() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.app1.name=app1",
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app2.name=app2",
                        "firebase.apps.app2.project-id=app2-project"
                )
                .run(context -> {
                    assertThat(context).hasBean("defaultFirebaseApp");
                    assertThat(context).hasBean("app1FirebaseApp");
                    assertThat(context).hasBean("app2FirebaseApp");
                });
    }

    @Test
    void whenNoDefaultApp_thenOnlyNamedAppsCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.app1.name=app1",
                        "firebase.apps.app1.project-id=app1-project"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean("defaultFirebaseApp");
                    assertThat(context).hasBean("app1FirebaseApp");
                });
    }

    @Test
    void withEnabled_multiFirebaseApp_withoutExplicitName() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app2.project-id=app2-project"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasBean("defaultFirebaseApp");
                    assertThat(context).hasBean("app1FirebaseApp");
                    assertThat(context).hasBean("app2FirebaseApp");
                });
    }

    @Test
    void whenDisabled_thenNoBeansCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withPropertyValues("firebase.enabled=false")
                .run(ctx -> {
                    assertThat(ctx).doesNotHaveBean(FirebaseConfigurationProperties.class);
                    assertThat(ctx).doesNotHaveBean(FirebaseApp.class);
                });
    }

    @Test
    void whenAllEnabled_thenBeansCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.db.url=http://localhost:0",
                        "firebase.apps.default.auth.enabled=true",
                        "firebase.apps.default.messaging.enabled=true",
                        "firebase.apps.default.storage.bucket=default-bucket",
                        "firebase.apps.default.firestore.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).hasSingleBean(FirebaseDatabase.class);
                    assertThat(context).hasSingleBean(FirebaseAuth.class);
                    assertThat(context).hasSingleBean(FirebaseMessaging.class);
                    assertThat(context).hasSingleBean(StorageClient.class);
                    assertThat(context).hasSingleBean(Firestore.class);
                });
    }

    @Test
    void whenAuthEnabled_thenFirebaseAuthBeanCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.auth.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).hasSingleBean(FirebaseAuth.class);
                });
    }

    @Test
    void whenMessagingEnabled_thenFirebaseMessagingBeanCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.enabled=true",
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.messaging.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).hasSingleBean(FirebaseMessaging.class);
                });
    }

    @Test
    void whenAdditionalServicesEnabled_thenDefaultBeansCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.auth.tenant-manager.enabled=true",
                        "firebase.apps.default.remote-config.enabled=true",
                        "firebase.apps.default.project-management.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var app = context.getBean(FirebaseApp.class);
                    // the tenant manager does not require the FirebaseAuth bean
                    assertThat(context).doesNotHaveBean(FirebaseAuth.class);
                    assertThat(context.getBean(TenantManager.class))
                            .isSameAs(FirebaseAuth.getInstance(app).getTenantManager());
                    assertThat(context.getBean(FirebaseRemoteConfig.class))
                            .isSameAs(FirebaseRemoteConfig.getInstance(app));
                    assertThat(context.getBean(FirebaseProjectManagement.class))
                            .isSameAs(FirebaseProjectManagement.getInstance(app));
                });
    }

    @Test
    void whenAdditionalServicesNotEnabled_thenNoDefaultBeans() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.auth.enabled=true",
                        "firebase.apps.default.remote-config.enabled=false"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(FirebaseAuth.class);
                    assertThat(context).doesNotHaveBean(TenantManager.class);
                    assertThat(context).doesNotHaveBean(FirebaseRemoteConfig.class);
                    assertThat(context).doesNotHaveBean(FirebaseProjectManagement.class);
                });
    }

    @Test
    void whenContextClosed_thenFirebaseAppsDeleted() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.app1.project-id=app1-project"
                )
                .run(context -> assertThat(FirebaseApp.getApps()).hasSize(2));

        assertThat(FirebaseApp.getApps()).isEmpty();
    }

    @Test
    void whenContextRestarted_thenFirebaseAppsReinitialized() {
        var runner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues("firebase.apps.default.project-id=default-project");

        runner.run(context -> assertThat(context).hasNotFailed());
        runner.run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void whenTwoContextsOpenWithSameProperties_thenAppsSharedUntilLastCloses() {
        var runner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.app1.project-id=app1-project"
                );

        runner.run(first -> {
            runner.run(second -> {
                assertThat(second).hasNotFailed();
                assertThat(second.getBean("defaultFirebaseApp")).isSameAs(first.getBean("defaultFirebaseApp"));
                assertThat(second.getBean("app1FirebaseApp")).isSameAs(first.getBean("app1FirebaseApp"));
            });
            // the first context still uses the apps after the second one closed
            assertThat(FirebaseApp.getApps()).hasSize(2);
        });

        assertThat(FirebaseApp.getApps()).isEmpty();
    }

    @Test
    void whenTwoContextsOpenWithDifferentProperties_thenSecondFails() {
        var runner = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class);

        runner.withPropertyValues("firebase.apps.default.project-id=first-project").run(first ->
                runner.withPropertyValues("firebase.apps.default.project-id=second-project").run(second ->
                        assertThat(second).hasFailed().getFailure().rootCause()
                                .isInstanceOf(FirebaseAppConflictException.class)
                                .hasMessageContaining("[DEFAULT]")
                                .hasMessageContaining("different properties")));

        assertThat(FirebaseApp.getApps()).isEmpty();
    }

    @Test
    void whenNamedAppsConfigured_thenFactoriesAreNotInitializedEarly() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class, RecordingPostProcessorConfiguration.class)
                .withPropertyValues("firebase.apps.app1.project-id=app1-project")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(RecordingPostProcessor.class).processed)
                            .contains("defaultFirebaseOptionsFactory", "mockFirebaseCredentialsFactory");
                });
    }

    @Configuration(proxyBeanMethods = false)
    static class RecordingPostProcessorConfiguration {
        @Bean
        static RecordingPostProcessor recordingPostProcessor() {
            return new RecordingPostProcessor();
        }
    }

    static class RecordingPostProcessor implements BeanPostProcessor {
        private final Set<String> processed = new HashSet<>();

        @Override
        public Object postProcessBeforeInitialization(Object bean, String beanName) {
            processed.add(beanName);
            return bean;
        }
    }

    @Test
    void whenUserDefinesOwnFirebaseApp_thenServiceBeansUseIt() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(CustomFirebaseAppConfiguration.class)
                .withPropertyValues("firebase.apps.default.auth.enabled=true")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(FirebaseApp.class);
                    assertThat(context).hasSingleBean(FirebaseAuth.class);
                    assertThat(context.getBean(FirebaseAuth.class))
                            .isSameAs(FirebaseAuth.getInstance(context.getBean(FirebaseApp.class)));
                });
    }

    @Test
    void whenDatabaseExplicitlyDisabled_thenNoDatabaseBean() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.db.url=http://localhost:0",
                        "firebase.apps.default.db.enabled=false",
                        "firebase.apps.default.storage.bucket=default-bucket",
                        "firebase.apps.default.storage.enabled=false"
                )
                .run(context -> {
                    assertThat(context).doesNotHaveBean(FirebaseDatabase.class);
                    assertThat(context).doesNotHaveBean(StorageClient.class);
                });
    }

    @Test
    void whenDatabaseUrlAndBucketBlank_thenNoDatabaseOrStorageBean() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.db.url=",
                        "firebase.apps.default.storage.bucket= "
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(FirebaseDatabase.class);
                    assertThat(context).doesNotHaveBean(StorageClient.class);
                });
    }

    @Test
    void propertiesDefaultsMatchAutoConfigurationDefaults() {
        var props = new FirebaseProperties();
        assertThat(props.getDb().isEnabled()).isTrue();
        assertThat(props.getStorage().isEnabled()).isTrue();
        assertThat(props.getAuth().isEnabled()).isFalse();
        assertThat(props.getMessaging().isEnabled()).isFalse();
        assertThat(props.getFirestore().isEnabled()).isFalse();
        assertThat(props.getAuth().getTenantManager().isEnabled()).isFalse();
        assertThat(props.getRemoteConfig().isEnabled()).isFalse();
        assertThat(props.getProjectManagement().isEnabled()).isFalse();
        assertThat(FirebaseProperties.builder().build().getRemoteConfig()).isNotNull();
        assertThat(FirebaseAuthProperties.builder().build().getTenantManager()).isNotNull();
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomFirebaseAppConfiguration {
        @Bean(destroyMethod = "delete")
        FirebaseApp myFirebaseApp() {
            return FirebaseApp.initializeApp(FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.newBuilder().build())
                    .setProjectId("custom-project")
                    .build(), "custom");
        }
    }

    @Test
    void whenNamedAppServicesEnabled_thenNamedServiceBeansCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=default-project",
                        "firebase.apps.default.auth.enabled=true",
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app1.db.url=http://localhost:0",
                        "firebase.apps.app1.auth.enabled=true",
                        "firebase.apps.app1.messaging.enabled=true",
                        "firebase.apps.app1.storage.bucket=app1-bucket",
                        "firebase.apps.app1.firestore.enabled=true",
                        "firebase.apps.app1.auth.tenant-manager.enabled=true",
                        "firebase.apps.app1.remote-config.enabled=true",
                        "firebase.apps.app1.project-management.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var app1 = context.getBean("app1FirebaseApp", FirebaseApp.class);
                    assertThat(context.getBean("app1FirebaseAuth")).isSameAs(FirebaseAuth.getInstance(app1));
                    assertThat(context.getBean("app1FirebaseDatabase")).isSameAs(FirebaseDatabase.getInstance(app1));
                    assertThat(context.getBean("app1FirebaseMessaging")).isSameAs(FirebaseMessaging.getInstance(app1));
                    assertThat(context.getBean("app1StorageClient")).isSameAs(StorageClient.getInstance(app1));
                    assertThat(context).hasBean("app1Firestore");
                    assertThat(context.getBean("app1TenantManager"))
                            .isSameAs(FirebaseAuth.getInstance(app1).getTenantManager());
                    assertThat(context.getBean("app1FirebaseRemoteConfig"))
                            .isSameAs(FirebaseRemoteConfig.getInstance(app1));
                    assertThat(context.getBean("app1FirebaseProjectManagement"))
                            .isSameAs(FirebaseProjectManagement.getInstance(app1));
                    // the default app's beans stay injectable by type
                    var defaultApp = context.getBean("defaultFirebaseApp", FirebaseApp.class);
                    assertThat(context.getBean(FirebaseAuth.class)).isSameAs(FirebaseAuth.getInstance(defaultApp));
                });
    }

    @Test
    void whenNamedAppServicesNotEnabled_thenNoNamedServiceBeans() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app1.db.url=http://localhost:0",
                        "firebase.apps.app1.db.enabled=false"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(FirebaseAuth.class);
                    assertThat(context).doesNotHaveBean(FirebaseDatabase.class);
                    assertThat(context).doesNotHaveBean(FirebaseMessaging.class);
                    assertThat(context).doesNotHaveBean(StorageClient.class);
                    assertThat(context).doesNotHaveBean(Firestore.class);
                    assertThat(context).doesNotHaveBean(TenantManager.class);
                    assertThat(context).doesNotHaveBean(FirebaseRemoteConfig.class);
                    assertThat(context).doesNotHaveBean(FirebaseProjectManagement.class);
                });
    }

    @Test
    void whenOnlyNamedAppTenantManagerEnabled_thenTenantManagerWithoutAuthBean() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app1.auth.tenant-manager.enabled=true"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasBean("app1TenantManager");
                    assertThat(context).doesNotHaveBean("app1FirebaseAuth");
                });
    }

    @Test
    void whenUserProvidesOptionsFactory_thenItIsUsed() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(CustomOptionsFactoryConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.default.project-id=ignored",
                        "firebase.apps.app1.project-id=ignored"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(FirebaseOptionsFactory.class);
                    assertThat(context).doesNotHaveBean("defaultFirebaseOptionsFactory");
                    assertThat(context.getBean("defaultFirebaseApp", FirebaseApp.class).getOptions().getProjectId())
                            .isEqualTo("custom-project");
                    assertThat(context.getBean("app1FirebaseApp", FirebaseApp.class).getOptions().getProjectId())
                            .isEqualTo("custom-project");
                });
    }

    @Test
    void whenUserProvidesCredentialsFactory_thenDefaultNotCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues("firebase.apps.default.project-id=default-project")
                .run(context -> {
                    assertThat(context).hasSingleBean(FirebaseCredentialsFactory.class);
                    assertThat(context).doesNotHaveBean("defaultFirebaseCredentialsFactory");
                });
    }

    @Test
    void whenTwoAppsShareExplicitName_thenStartupFails() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues(
                        "firebase.apps.app1.name=same",
                        "firebase.apps.app1.project-id=app1-project",
                        "firebase.apps.app2.name=same",
                        "firebase.apps.app2.project-id=app2-project"
                )
                .run(context -> assertThat(context).hasFailed()
                        .getFailure().rootCause().hasMessageContaining("same"));
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomOptionsFactoryConfiguration {
        @Bean
        FirebaseOptionsFactory customOptionsFactory() {
            return properties -> FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.newBuilder().build())
                    .setProjectId("custom-project")
                    .build();
        }
    }

    @Test
    void emulatorConnectionDetailsApplyToAllAppsAndAuthWhileContextIsOpen() {
        var authHost = "container-auth:9099";
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withBean(FirebaseEmulatorConnectionDetails.class, () -> new FirebaseEmulatorConnectionDetails() {
                    @Override
                    public String getAuthHost() {
                        return authHost;
                    }

                    @Override
                    public String getDatabaseHost() {
                        return "container-db:9000";
                    }

                    @Override
                    public String getFirestoreHost() {
                        return "container-firestore:8080";
                    }
                })
                .withPropertyValues(
                        "firebase.apps.default.project-id=demo-project",
                        "firebase.apps.default.db.url=https://demo-project-default-rtdb.firebaseio.com",
                        "firebase.apps.default.emulator.firestore-host=localhost:8080",
                        "firebase.apps.app1.name=app1",
                        "firebase.apps.app1.project-id=demo-project"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var defaultApp = context.getBean("defaultFirebaseApp", FirebaseApp.class);
                    var app1 = context.getBean("app1FirebaseApp", FirebaseApp.class);
                    assertThat(defaultApp.getOptions().getDatabaseUrl())
                            .isEqualTo("http://container-db:9000/?ns=demo-project-default-rtdb");
                    assertThat(ImplFirebaseTrampolines.getFirestoreOptions(defaultApp).getEmulatorHost())
                            .isEqualTo("container-firestore:8080");
                    assertThat(ImplFirebaseTrampolines.getFirestoreOptions(app1).getEmulatorHost())
                            .isEqualTo("container-firestore:8080");
                    assertThat(FirebaseProcessEnvironment.getenv("FIREBASE_AUTH_EMULATOR_HOST")).isEqualTo(authHost);
                });

        assertThat(FirebaseProcessEnvironment.getenv("FIREBASE_AUTH_EMULATOR_HOST")).isNotEqualTo(authHost);
    }

    @Test
    void withoutEmulatorConnectionDetails_authEmulatorHostIsUntouched() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FirebaseAutoConfiguration.class))
                .withUserConfiguration(FirebaseTestConfiguration.class)
                .withPropertyValues("firebase.apps.default.project-id=demo-project")
                .run(context -> assertThat(FirebaseProcessEnvironment.getenv("FIREBASE_AUTH_EMULATOR_HOST"))
                        .isEqualTo(System.getenv("FIREBASE_AUTH_EMULATOR_HOST")));
    }
}
