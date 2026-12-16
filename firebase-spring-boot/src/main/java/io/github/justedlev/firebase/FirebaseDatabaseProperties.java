package io.github.justedlev.firebase;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class FirebaseDatabaseProperties {
    private boolean enabled;
    private String url;
}
