package io.github.justedlev.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import io.github.justedlev.firebase.FirebaseCredentialsException.Reason;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.StringUtils;

import java.io.IOException;

public record DefaultFirebaseCredentialsFactory(ResourceLoader resourceLoader) implements FirebaseCredentialsFactory {
    @Override
    public GoogleCredentials create(FirebaseProperties properties) {
        var location = properties.getCredentials();
        if (!StringUtils.hasText(location)) {
            try {
                return GoogleCredentials.getApplicationDefault();
            } catch (IOException e) {
                throw new FirebaseCredentialsException("Failed to load application default Google credentials",
                        Reason.APPLICATION_DEFAULT_UNAVAILABLE, null, e);
            }
        }
        var resource = resourceLoader.getResource(location);
        try (var in = resource.getInputStream()) {
            return GoogleCredentials.fromStream(in);
        } catch (IOException e) {
            var reason = resource.exists() ? Reason.RESOURCE_INVALID : Reason.RESOURCE_NOT_FOUND;
            throw new FirebaseCredentialsException(
                    "Failed to load Google credentials from '" + location + "'", reason, location, e);
        }
    }
}
