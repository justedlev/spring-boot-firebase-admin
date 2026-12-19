package io.github.justedlev.firebase.autoconfigure;

import com.google.api.client.util.Key;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.Message;
import io.github.justedlev.firebase.FirebaseAuthProperties;
import io.github.justedlev.firebase.FirebaseDatabaseProperties;
import io.github.justedlev.firebase.FirebaseMessagingProperties;
import io.github.justedlev.firebase.FirestoreProperties;
import io.github.justedlev.firebase.StorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.TypeReference;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

import static org.assertj.core.api.Assertions.assertThat;

class FirebaseRuntimeHintsTest {
    private final RuntimeHints hints = new RuntimeHints();

    @BeforeEach
    void registerHints() {
        new FirebaseRuntimeHints().registerHints(hints, getClass().getClassLoader());
    }

    @Test
    void registersFirebaseAdminVersionResource() {
        assertThat(RuntimeHintsPredicates.resource().forResource("admin_sdk.properties")).accepts(hints);
    }

    @Test
    void registersBindingOfNestedServiceProperties() {
        var reflection = RuntimeHintsPredicates.reflection();
        assertThat(reflection.onMethodInvocation(FirebaseAuthProperties.class, "setEnabled")).accepts(hints);
        assertThat(reflection.onMethodInvocation(FirebaseDatabaseProperties.class, "setUrl")).accepts(hints);
        assertThat(reflection.onMethodInvocation(FirebaseMessagingProperties.class, "setEnabled")).accepts(hints);
        assertThat(reflection.onMethodInvocation(StorageProperties.class, "setBucket")).accepts(hints);
        assertThat(reflection.onMethodInvocation(FirestoreProperties.class, "setEnabled")).accepts(hints);
    }

    @ParameterizedTest
    @ValueSource(classes = {Message.class, FirebaseOptions.Builder.class})
    void registersPublicJsonModels(Class<?> type) {
        assertJsonModelRegistered(TypeReference.of(type));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "com.google.firebase.auth.internal.GetAccountInfoResponse",
            "com.google.firebase.auth.internal.BatchDeleteResponse$ErrorInfo",
            "com.google.firebase.internal.AbstractPlatformErrorHandler$PlatformErrorResponse",
            "com.google.firebase.messaging.internal.MessagingServiceResponse"
    })
    void registersInternalJsonModels(String className) {
        assertJsonModelRegistered(TypeReference.of(className));
    }

    @Test
    void doesNotRegisterTypesWithoutKeyFields() {
        assertThat(RuntimeHintsPredicates.reflection().onType(FirebaseApp.class)).rejects(hints);
    }

    @Test
    void findsOnlyFirebaseAdminTypesWithKeyFields() {
        assertThat(FirebaseRuntimeHints.firebaseAdminJsonModels(getClass().getClassLoader()))
                .isNotEmpty()
                .allSatisfy(type -> {
                    assertThat(type.getName()).startsWith("com.google.firebase.");
                    assertThat(type.getDeclaredFields())
                            .anyMatch(field -> field.isAnnotationPresent(Key.class));
                });
    }

    private void assertJsonModelRegistered(TypeReference type) {
        assertThat(RuntimeHintsPredicates.reflection().onType(type)
                .withMemberCategories(FirebaseRuntimeHints.JSON_MODEL_MEMBER_CATEGORIES))
                .as("reflection hints for %s", type)
                .accepts(hints);
    }
}
