package io.github.justedlev.firebase.autoconfigure;

import io.github.justedlev.firebase.config.FirebaseConfigurationProperties;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * Backs {@link ConditionalOnDefaultFirebaseAppText}.
 */
class DefaultFirebaseAppTextCondition extends SpringBootCondition {
    private static final String DEFAULT_APP_PREFIX =
            FirebaseConfigurationProperties.PREFIX + ".apps." + FirebaseConfigurationProperties.DEFAULT_APP_NAME + ".";

    @NonNull
    @Override
    public ConditionOutcome getMatchOutcome(@NonNull ConditionContext context, @NonNull AnnotatedTypeMetadata metadata) {
        var attributes = Objects.requireNonNull(
                metadata.getAnnotationAttributes(ConditionalOnDefaultFirebaseAppText.class.getName()));
        var name = DEFAULT_APP_PREFIX + attributes.get("value");
        var message = ConditionMessage.forCondition(ConditionalOnDefaultFirebaseAppText.class, "(" + name + ")");
        var hasText = Binder.get(context.getEnvironment())
                .bind(name, String.class)
                .map(StringUtils::hasText)
                .orElse(false);

        if (hasText) {
            return ConditionOutcome.match(message.found("property").items(name));
        }

        return ConditionOutcome.noMatch(message.didNotFind("non-blank property").items(name));
    }
}
