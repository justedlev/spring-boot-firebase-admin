package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class StorageProperties {
    /**
     * Whether to register a {@code StorageClient} bean. Only takes effect when {@code bucket} is set.
     */
    @lombok.Builder.Default
    private boolean enabled = true;
    /**
     * The default Cloud Storage bucket name, without the {@code gs://} prefix.
     */
    private @Nullable String bucket;
}
