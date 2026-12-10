package io.github.justedlev.firebase.autoconfigure;

import org.springframework.context.annotation.Conditional;

import java.lang.annotation.*;

/**
 * Matches when a property of the {@code default} Firebase application has text, i.e. it is set and not blank.
 * Unlike {@code @ConditionalOnProperty}, an empty value does not match, so the default application treats
 * {@code db.url} and {@code storage.bucket} the same way as named applications do.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
@Conditional(DefaultFirebaseAppTextCondition.class)
@interface ConditionalOnDefaultFirebaseAppText {
    /**
     * The property path relative to {@code firebase.apps.default}, e.g. {@code db.url}.
     */
    String value();
}
