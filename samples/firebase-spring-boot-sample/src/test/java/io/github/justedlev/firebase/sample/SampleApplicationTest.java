package io.github.justedlev.firebase.sample;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test: the context starts and wires both apps. Creating the Firebase clients makes no network calls, so this
 * needs neither credentials nor the emulators.
 */
@SpringBootTest
@ActiveProfiles("emulator")
class SampleApplicationTest {
    @Autowired
    private FirebaseApp firebaseApp;
    @Autowired
    @Qualifier("auditFirebaseApp")
    private FirebaseApp auditFirebaseApp;
    @Autowired
    private FirebaseAuth firebaseAuth;
    @Autowired
    private FirebaseDatabase firebaseDatabase;
    @Autowired
    private Firestore firestore;
    @Autowired
    @Qualifier("auditFirestore")
    private Firestore auditFirestore;

    @Test
    void wiresDefaultAndNamedApps() {
        assertThat(firebaseApp.getName()).isEqualTo(FirebaseApp.DEFAULT_APP_NAME);
        assertThat(auditFirebaseApp.getName()).isEqualTo("audit");
        assertThat(firebaseAuth).isNotNull();
        assertThat(firebaseDatabase.getApp()).isSameAs(firebaseApp);
        assertThat(firestore).isNotSameAs(auditFirestore);
    }
}
