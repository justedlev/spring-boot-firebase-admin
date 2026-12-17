package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class TenantManagerProperties {
    /**
     * Whether to register a {@code TenantManager} bean. Independent of {@code auth.enabled}.
     */
    private boolean enabled;
}
