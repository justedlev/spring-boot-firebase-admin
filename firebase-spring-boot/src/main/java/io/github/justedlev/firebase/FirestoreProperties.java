package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirestoreProperties {
    /**
     * Whether to register a {@code Firestore} bean.
     */
    private boolean enabled;
}
