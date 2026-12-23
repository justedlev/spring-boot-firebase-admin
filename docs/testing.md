# 🧪 Testing with the Firebase Emulator Suite

The Admin SDK switches to the emulators when `FIREBASE_AUTH_EMULATOR_HOST`, `FIREBASE_DATABASE_EMULATOR_HOST` or
`FIRESTORE_EMULATOR_HOST` are set (`firebase emulators:exec` sets them for you). Use a `demo-` project ID so nothing
can reach a real project.

The Realtime Database and Firestore emulators can also be set per app through properties, which work with Spring
profiles and test property sources:

```yaml
firebase:
  apps:
    default:
      project-id: demo-my-project
      db:
        url: https://demo-my-project-default-rtdb.firebaseio.com
      firestore:
        enabled: true
      emulator:
        database-host: localhost:9000 # connects to http://localhost:9000/?ns=demo-my-project-default-rtdb
        firestore-host: localhost:8080
```

A `db.url` that already points at the emulator, such as `http://localhost:9000?ns=demo-my-project-default-rtdb`, works
too.

| Service           | Environment variable              | Property                  | Notes                                                                                                   |
|-------------------|-----------------------------------|---------------------------|---------------------------------------------------------------------------------------------------------|
| Authentication    | `FIREBASE_AUTH_EMULATOR_HOST`     | -                         | The Admin SDK reads only the environment variable, for every app in the JVM; there is no per-app option |
| Realtime Database | `FIREBASE_DATABASE_EMULATOR_HOST` | `emulator.database-host`  | The property wins when both are set                                                                     |
| Firestore         | `FIRESTORE_EMULATOR_HOST`         | `emulator.firestore-host` | The property wins when both are set                                                                     |
| Cloud Storage     | -                                 | -                         | `StorageClient` cannot target the Storage emulator                                                      |

## Testcontainers

`firebase-spring-boot-testcontainers` runs the Authentication, Realtime Database and Firestore emulators in Docker and
connects the starter to them through `@ServiceConnection`, with no Firebase CLI or environment variables needed:

<!-- x-release-please-start-version -->

```xml

<dependency>
    <groupId>io.github.justedlev</groupId>
    <artifactId>firebase-spring-boot-testcontainers</artifactId>
    <version>3.1.0</version>
    <scope>test</scope>
</dependency>
```

<!-- x-release-please-end -->

```java
@SpringBootTest(properties = {
        "firebase.apps.default.project-id=demo-my-project",
        "firebase.apps.default.db.url=https://demo-my-project-default-rtdb.firebaseio.com",
        "firebase.apps.default.auth.enabled=true",
        "firebase.apps.default.firestore.enabled=true"
})
@Testcontainers
class MyFirebaseTests {
    @Container
    @ServiceConnection
    static FirebaseEmulatorContainer firebase = new FirebaseEmulatorContainer();
}
```

The container's hosts apply to every app the starter creates and take precedence over the `emulator.*` properties.

- There is no official emulator image. The container defaults to a pinned tag of the community
  [`andreysenov/firebase-tools`](https://github.com/AndreySenov/firebase-tools-docker) image. To use another image that
  provides the `firebase` CLI and the emulators, pass
  `DockerImageName.parse("...").asCompatibleSubstituteFor(FirebaseEmulatorContainer.DEFAULT_IMAGE_NAME)`.
- The emulators accept any project ID (use a `demo-` one) and allow all reads and writes unless `withDatabaseRules` or
  `withFirestoreRules` set security rules.
- Authentication: the Admin SDK reads the emulator host only process-wide, so while the context is open every
  `FirebaseAuth` in the JVM uses the container, and in emulator mode it accepts unsigned ID tokens. Avoid two open
  contexts connected to different containers.
- A `FirestoreEmulatorContainer` from the Testcontainers GCloud module (`testcontainers-gcloud`, Google's Cloud SDK
  image) works with `@ServiceConnection` too, for Firestore only.
- Use one emulator container per application context.
- To connect without a container, or from a custom `FirebaseOptionsFactory`, define or inject a
  `FirebaseEmulatorConnectionDetails` bean.
