package io.github.justedlev.firebase;

import io.github.justedlev.firebase.autoconfigure.FirebaseAutoConfiguration;
import io.github.justedlev.firebase.autoconfigure.FirebaseResourceServerAutoConfiguration;
import io.github.justedlev.firebase.autoconfigure.FirebaseHealthContributorAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;

import static org.assertj.core.api.Assertions.assertThat;

class AutoConfigurationRegistrationTest {
    @Test
    void firebaseAutoConfigurationIsDiscoverable() {
        var candidates = ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader());

        assertThat(candidates).contains(
                FirebaseAutoConfiguration.class.getName(),
                FirebaseResourceServerAutoConfiguration.class.getName()
        );
    }

    @Test
    void firebaseHealthContributorAutoConfigurationIsDiscoverable() {
        var candidates = ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader());

        assertThat(candidates).contains(FirebaseHealthContributorAutoConfiguration.class.getName());
    }
}
