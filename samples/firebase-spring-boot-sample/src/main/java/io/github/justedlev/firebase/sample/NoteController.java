package io.github.justedlev.firebase.sample;

import com.google.cloud.firestore.Firestore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Cloud Firestore through two apps: notes go to the {@code default} app's {@link Firestore} (the {@code @Primary}
 * bean), and an audit entry for each one goes to the named {@code audit} app's {@code auditFirestore} bean.
 */
@RestController
@RequestMapping("/notes")
class NoteController {
    private final Firestore firestore;
    private final Firestore auditFirestore;

    NoteController(Firestore firestore, @Qualifier("auditFirestore") Firestore auditFirestore) {
        this.firestore = firestore;
        this.auditFirestore = auditFirestore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Note create(@RequestBody NewNote request) throws ExecutionException, InterruptedException {
        var document = firestore.collection("notes").add(Map.of("text", request.text())).get();
        auditFirestore.collection("audit")
                .add(Map.of("action", "note-created", "noteId", document.getId(), "at", Instant.now().toString()))
                .get();
        return new Note(document.getId(), request.text());
    }

    @GetMapping("/{id}")
    Note get(@PathVariable String id) throws ExecutionException, InterruptedException {
        var snapshot = firestore.collection("notes").document(id).get().get();
        if (!snapshot.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
        return new Note(snapshot.getId(), snapshot.getString("text"));
    }

    record NewNote(String text) {
    }

    record Note(String id, String text) {
    }
}
