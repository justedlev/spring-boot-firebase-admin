package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseDatabaseProperties {
    /**
     * Whether to register a {@code FirebaseDatabase} bean. Only takes effect when {@code url} is set.
     */
    @lombok.Builder.Default
    private boolean enabled = true;
    /**
     * The Realtime Database URL, e.g. {@code https://<project-id>-default-rtdb.firebaseio.com}.
     */
    private @Nullable String url;
}
