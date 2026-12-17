package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseRemoteConfigProperties {
    /**
     * Whether to register a {@code FirebaseRemoteConfig} bean.
     */
    private boolean enabled;
}
