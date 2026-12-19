package io.github.justedlev.firebase;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.config.FirebaseTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.test.tools.CompileWithForkedClassLoader;
import org.springframework.core.test.tools.TestCompiler;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the auto-configuration through Spring's ahead-of-time processing, compiles the generated code and
 * starts a context from it on the JVM, as a native image would at runtime.
 */
@CompileWithForkedClassLoader
class FirebaseAotProcessingTest {
    @AfterEach
    void afterEach() {
        FirebaseApp.getApps().forEach(FirebaseApp::delete);
    }

    @Test
    void namedAppsAreRegisteredAtRuntime() {
        var properties = TestPropertyValues.of(
                "firebase.apps.default.project-id=default-project",
                "firebase.apps.default.auth.enabled=true",
                "firebase.apps.secondary.project-id=secondary-project",
                "firebase.apps.secondary.auth.enabled=true"
        );
        var generationContext = new TestGenerationContext();
        try (var buildContext = new AnnotationConfigApplicationContext()) {
            properties.applyTo(buildContext);
            // user configuration first, so that @ConditionalOnMissingBean sees it, as with auto-configuration ordering
            buildContext.register(FirebaseTestConfiguration.class, FirebaseAutoConfiguration.class);
            var initializerClass = new ApplicationContextAotGenerator()
                    .processAheadOfTime(buildContext, generationContext);
            generationContext.writeGeneratedContent();
            assertThat(RuntimeHintsPredicates.reflection().onMethodInvocation(FirebaseDatabaseProperties.class, "setUrl"))
                    .as("hints from FirebaseRuntimeHints")
                    .accepts(generationContext.getRuntimeHints());

            TestCompiler.forSystem().with(generationContext).compile(compiled -> {
                try (var runtimeContext = new GenericApplicationContext()) {
                    properties.applyTo(runtimeContext);
                    @SuppressWarnings("unchecked")
                    ApplicationContextInitializer<GenericApplicationContext> initializer =
                            compiled.getInstance(ApplicationContextInitializer.class, initializerClass.reflectionName());
                    initializer.initialize(runtimeContext);
                    runtimeContext.refresh();

                    assertThat(runtimeContext.getBean("defaultFirebaseApp", FirebaseApp.class).getName())
                            .isEqualTo(FirebaseApp.DEFAULT_APP_NAME);
                    assertThat(runtimeContext.getBean("secondaryFirebaseApp", FirebaseApp.class).getName())
                            .isEqualTo("secondary");
                    assertThat(runtimeContext.getBeansOfType(FirebaseAuth.class))
                            .containsOnlyKeys("defaultFirebaseAuth", "secondaryFirebaseAuth");
                }
            });
        }
    }
}
