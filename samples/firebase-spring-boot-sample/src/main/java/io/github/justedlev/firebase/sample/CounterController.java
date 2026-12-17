package io.github.justedlev.firebase.sample;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Realtime Database through the {@code default} app's {@link FirebaseDatabase} bean: an atomic counter.
 */
@RestController
@RequestMapping("/counters")
class CounterController {
    private final FirebaseDatabase database;

    CounterController(FirebaseDatabase database) {
        this.database = database;
    }

    @PostMapping("/{name}")
    Counter increment(@PathVariable String name) throws ExecutionException, InterruptedException, TimeoutException {
        var result = new CompletableFuture<Long>();
        database.getReference("counters").child(name).runTransaction(new Transaction.Handler() {
            @Override
            public Transaction.Result doTransaction(MutableData current) {
                var value = current.getValue(Long.class);
                current.setValue(value == null ? 1 : value + 1);
                return Transaction.success(current);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                if (error != null) {
                    result.completeExceptionally(error.toException());
                } else {
                    result.complete(snapshot.getValue(Long.class));
                }
            }
        });
        return new Counter(name, result.get(10, TimeUnit.SECONDS));
    }

    record Counter(String name, long value) {
    }
}
