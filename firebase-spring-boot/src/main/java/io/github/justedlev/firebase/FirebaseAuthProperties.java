package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseAuthProperties {
    private boolean enabled;
    /**
     * Multi-tenancy {@code TenantManager} settings.
     */
    @lombok.Builder.Default
    private TenantManagerProperties tenantManager = new TenantManagerProperties();
}
