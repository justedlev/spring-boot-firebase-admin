package io.github.justedlev.firebase.sample;

import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Firebase Authentication through the {@code default} app's {@link FirebaseAuth} bean.
 */
@RestController
@RequestMapping("/users")
class UserController {
    private final FirebaseAuth firebaseAuth;

    UserController(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    User create(@RequestBody NewUser request) throws FirebaseAuthException {
        var user = firebaseAuth.createUser(new UserRecord.CreateRequest()
                .setEmail(request.email())
                .setPassword(request.password()));
        return User.from(user);
    }

    @GetMapping("/{uid}")
    User get(@PathVariable String uid) throws FirebaseAuthException {
        try {
            return User.from(firebaseAuth.getUser(uid));
        } catch (FirebaseAuthException e) {
            if (e.getAuthErrorCode() == AuthErrorCode.USER_NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found", e);
            }
            throw e;
        }
    }

    record NewUser(String email, String password) {
    }

    record User(String uid, String email) {
        static User from(UserRecord user) {
            return new User(user.getUid(), user.getEmail());
        }
    }
}
