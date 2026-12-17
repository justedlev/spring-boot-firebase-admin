package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseProjectManagementProperties {
    /**
     * Whether to register a {@code FirebaseProjectManagement} bean.
     */
    private boolean enabled;
}
