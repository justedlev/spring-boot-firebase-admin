package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseAuthProperties {
    /**
     * Whether to register a {@code FirebaseAuth} bean.
     */
    private boolean enabled;
}
