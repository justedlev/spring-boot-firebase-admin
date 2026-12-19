package io.github.justedlev.firebase.autoconfigure;

import com.google.firebase.auth.FirebaseAuth;
import io.github.justedlev.firebase.FirebaseProperties;
import io.github.justedlev.firebase.config.FirebaseConfigurationProperties;
import io.github.justedlev.firebase.security.FirebaseIdTokenValidators;
import io.github.justedlev.firebase.security.FirebaseResourceServerProperties;
import io.github.justedlev.firebase.security.FirebaseRevocationValidator;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.StringUtils;

import java.util.Optional;

import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.DEFAULT_APP_NAME;
import static io.github.justedlev.firebase.config.FirebaseConfigurationProperties.PREFIX;

/**
 * Registers a {@link JwtDecoder} that accepts Firebase ID tokens when
 * {@code firebase.resource-server.enabled} is {@code true}. It runs before Spring Boot's OAuth2
 * resource server auto-configuration, which then backs off its own decoder and, in a servlet
 * application without a custom {@code SecurityFilterChain}, secures every request with it.
 */
@AutoConfiguration(
        after = FirebaseAutoConfiguration.class,
        beforeName = {
                "org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration",
                "org.springframework.boot.security.oauth2.server.resource.autoconfigure.web.OAuth2ResourceServerWebSecurityAutoConfiguration"
        }
)
@ConditionalOnClass(NimbusJwtDecoder.class)
@ConditionalOnBooleanProperty(prefix = PREFIX, value = "enabled", matchIfMissing = true)
@ConditionalOnBooleanProperty(prefix = FirebaseResourceServerProperties.PREFIX, value = "enabled")
@EnableConfigurationProperties(FirebaseResourceServerProperties.class)
public class FirebaseResourceServerAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public JwtDecoder firebaseJwtDecoder(FirebaseResourceServerProperties properties,
                                         ObjectProvider<FirebaseConfigurationProperties> firebaseProperties,
                                         ObjectProvider<FirebaseAuth> firebaseAuth) {
        var projectId = resolveProjectId(properties, firebaseProperties.getIfAvailable());
        var validator = FirebaseIdTokenValidators.create(projectId);
        if (properties.isCheckRevoked()) {
            var auth = firebaseAuth.getIfAvailable();
            if (auth == null) {
                throw new IllegalStateException("'" + FirebaseResourceServerProperties.PREFIX
                        + ".check-revoked' requires a FirebaseAuth bean; set '" + PREFIX + ".apps."
                        + DEFAULT_APP_NAME + ".auth.enabled=true'");
            }
            validator = new DelegatingOAuth2TokenValidator<>(validator, new FirebaseRevocationValidator(auth));
        }
        var decoder = NimbusJwtDecoder.withJwkSetUri(FirebaseIdTokenValidators.JWK_SET_URI)
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private static String resolveProjectId(FirebaseResourceServerProperties properties,
                                           @Nullable FirebaseConfigurationProperties firebaseProperties) {
        if (StringUtils.hasText(properties.getProjectId())) {
            return properties.getProjectId();
        }
        return Optional.ofNullable(firebaseProperties)
                .map(props -> props.getApps().get(DEFAULT_APP_NAME))
                .map(FirebaseProperties::getProjectId)
                .filter(StringUtils::hasText)
                .orElseThrow(() -> new IllegalStateException("Set '" + FirebaseResourceServerProperties.PREFIX
                        + ".project-id' or '" + PREFIX + ".apps." + DEFAULT_APP_NAME
                        + ".project-id' to verify Firebase ID tokens"));
    }
}
