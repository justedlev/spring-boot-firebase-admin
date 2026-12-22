package io.github.justedlev.firebase;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.internal.FirebaseProcessEnvironment;
import com.google.firebase.ImplFirebaseTrampolines;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.projectmanagement.FirebaseProjectManagement;
import com.google.firebase.auth.multitenancy.TenantManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.StorageClient;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.config.FirebaseAppConflictException;
import io.github.justedlev.firebase.config.FirebaseConfigurationProperties;
import io.github.justedlev.firebase.config.FirebaseTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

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
}
