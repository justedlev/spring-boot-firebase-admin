# Sample application

A small Spring Boot application that uses `firebase-spring-boot-starter` the way a consumer would. It is built and
smoke-tested with the rest of the reactor but is never published.

It shows:

- the `default` app plus a named `audit` app, configured in [`application.yaml`](src/main/resources/application.yaml)
- Firebase Authentication through the `@Primary` `FirebaseAuth` bean: [`UserController`](src/main/java/io/github/justedlev/firebase/sample/UserController.java)
- Cloud Firestore through both apps, injecting the named app's bean with `@Qualifier("auditFirestore")`:
  [`NoteController`](src/main/java/io/github/justedlev/firebase/sample/NoteController.java)
- a Realtime Database transaction: [`CounterController`](src/main/java/io/github/justedlev/firebase/sample/CounterController.java)
- running against the Firebase Emulator Suite with a `demo-` project:
  [`EmulatorConfiguration`](src/main/java/io/github/justedlev/firebase/sample/EmulatorConfiguration.java)

> [!NOTE]
> Protecting the endpoints with Firebase ID tokens through Spring Security will be added once the resource server
> integration ([#151](https://github.com/justedlev/spring-boot-firebase-admin/pull/151)) is merged.

## Run against the Firebase Emulator Suite

You need Node.js 20+ and Java 21+ for the emulators. From the repository root, install the starter into your local
Maven repository, then start the emulators with the repository's `firebase.json` and run the sample inside them:

```bash
./mvnw -B install -DskipTests
```

```bash
npx -y firebase-tools@15.33.0 emulators:exec --project demo-firebase-spring-boot \
  "./mvnw -f samples/firebase-spring-boot-sample spring-boot:run -Dspring-boot.run.profiles=emulator"
```

`emulators:exec` exports the `*_EMULATOR_HOST` variables the Admin SDK reads. The `emulator` profile replaces
Application Default Credentials with the emulators' `owner` token, which acts as an admin and bypasses the deny-all
rules in `emulator/`. The `demo-` project ID guarantees nothing reaches a real Firebase project.

The application listens on port 8081, because the Firestore emulator uses 8080:

```bash
curl -i -X POST localhost:8081/users -H 'Content-Type: application/json' \
  -d '{"email":"ada@example.com","password":"secret123"}'
```

```bash
curl -i localhost:8081/users/<uid>
```

```bash
curl -i -X POST localhost:8081/notes -H 'Content-Type: application/json' -d '{"text":"Hello, Firestore"}'
```

```bash
curl -i localhost:8081/notes/<id>
```

```bash
curl -i -X POST localhost:8081/counters/visits
```

Press `Ctrl+C` to stop the application; the emulators stop with it.

## Run against a Firebase project

Run without the `emulator` profile and with
[Application Default Credentials](https://cloud.google.com/docs/authentication/application-default-credentials)
for a project where Firestore and the Realtime Database are set up:

```bash
FIREBASE_PROJECT_ID=my-project \
FIREBASE_DATABASE_URL=https://my-project-default-rtdb.firebaseio.com \
GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account.json \
./mvnw -f samples/firebase-spring-boot-sample spring-boot:run
```
