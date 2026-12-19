<img src="./docs/assets/logo.svg" alt="logo" align="right" height="96" width="96"/>

# Spring Boot Firebase Admin

[![language](https://img.shields.io/badge/Java%2017-e6892e.svg?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![framework](https://img.shields.io/badge/Spring%20Boot%20-6DB33F.svg?logo=springboot&logoColor=white)](https://docs.spring.io/spring-boot/index.html)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.justedlev/firebase-spring-boot-starter?logo=apachemaven&label=Maven%20Central)](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter)
[![license](https://img.shields.io/github/license/justedlev/spring-boot-firebase-admin?label=License)](https://github.com/justedlev/spring-boot-firebase-admin)
[![issues](https://img.shields.io/github/issues/justedlev/spring-boot-firebase-admin)](https://github.com/justedlev/spring-boot-firebase-admin/issues)
[![stars](https://img.shields.io/github/stars/justedlev/spring-boot-firebase-admin)](https://github.com/justedlev/spring-boot-firebase-admin)

### 📋 About

A lightweight and production-ready Spring Boot starter for seamless integration with Firebase Admin SDK.

This project simplifies Firebase configuration in Spring Boot applications by providing auto-configuration, sensible
defaults, and flexible credential management.

### 🍃 Spring Boot Compatibility

| Version                                                                                                                                                                                                                                        | Spring Boot    | Status     | Maintenance branch                                                        |
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------|------------|---------------------------------------------------------------------------|
| 0.x.x                                                                                                                                                                                                                                          | 3.5.x          | ⚠️ Beta    | —                                                                         |
| [![1.x](https://img.shields.io/maven-central/v/io.github.justedlev/firebase-spring-boot-starter?versionPrefix=1.&label=1.x&logo=apachemaven)](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter/versions) | [2.7.x, 3.0.0) | ✅ Released | [`1.x`](https://github.com/justedlev/spring-boot-firebase-admin/tree/1.x) |
| [![2.x](https://img.shields.io/maven-central/v/io.github.justedlev/firebase-spring-boot-starter?versionPrefix=2.&label=2.x&logo=apachemaven)](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter/versions) | [3.5.x, 4.0.0) | ✅ Released | [`2.x`](https://github.com/justedlev/spring-boot-firebase-admin/tree/2.x) |
| [![3.x](https://img.shields.io/maven-central/v/io.github.justedlev/firebase-spring-boot-starter?versionPrefix=3.&label=3.x&logo=apachemaven)](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter/versions) | [4.0.x, 5.0.0) | ✅ Released | `main`                                                                    |

Bug fixes for an older Spring Boot generation should target that line's maintenance branch, not `main`. `main` tracks
the current generation (3.x); when the next generation begins, a maintenance branch is cut for the line it supersedes,
the same way `1.x` and `2.x` were cut.

### ✨ Features

- ✅ Auto-configures one or more `FirebaseApp`s from `firebase.apps.*`
- ✅ Opt-in service beans per app:
    - `FirebaseAuth`
    - `FirebaseDatabase` (Realtime Database)
    - `FirebaseMessaging` (Cloud Messaging)
    - `StorageClient` (Cloud Storage)
    - `Firestore`
    - `TenantManager` (Auth multi-tenancy)
    - `FirebaseRemoteConfig` (Remote Config)
    - `FirebaseProjectManagement` (Project Management)
- ✅ Credentials from the classpath, the filesystem, or
  [Application Default Credentials](https://cloud.google.com/docs/authentication/application-default-credentials)
- ✅ Opt-in Spring Security support: authenticate requests with Firebase ID tokens
- ✅ Extensible: replace `FirebaseCredentialsFactory` or `FirebaseOptionsFactory` with your own bean
- ✅ Apps are deleted cleanly on context shutdown (DevTools restarts and test contexts work)
- ✅ Actuator health check per `FirebaseApp` (see [Health check](#-health-check))
- ✅ Testcontainers `@ServiceConnection` support for the Firebase Emulator Suite

### 📦 Usage

#### Maven

<!-- x-release-please-start-version -->

```xml

<dependency>
    <groupId>io.github.justedlev</groupId>
    <artifactId>firebase-spring-boot-starter</artifactId>
    <version>3.1.0</version>
</dependency>
```

<!-- x-release-please-end -->

### ⚙️ Quick Start

1. Add configuration

```yaml
firebase:
  apps:
    default:
      project-id: <your-project-id>
      # omit to use Application Default Credentials
      credentials: classpath:firebase-service-account.json
      auth:
        enabled: true
      db:
        url: https://<your-project-id>-default-rtdb.firebaseio.com
```

2. Inject Firebase beans

```java

@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {
    private final FirebaseAuth firebaseAuth;

    @GetMapping("/users/{uid}")
    public String email(@PathVariable String uid) throws FirebaseAuthException {
        return firebaseAuth.getUser(uid).getEmail();
    }
}
```

> [!TIP]
> Common startup errors (a missing or invalid `credentials` resource, unavailable Application Default Credentials, or
> one app name configured differently in two open contexts) are reported by Spring Boot failure analyzers that name
> the property to fix.

### 🧩 Multiple apps

Every key under `firebase.apps` other than `default` registers a `FirebaseApp` bean named
`<key>FirebaseApp`, plus `<key>FirebaseAuth`, `<key>FirebaseDatabase`, `<key>FirebaseMessaging`,
`<key>StorageClient`, `<key>Firestore`, `<key>TenantManager`, `<key>FirebaseRemoteConfig` and
`<key>FirebaseProjectManagement` for the services enabled on it. The Firebase app name defaults to the key.

```yaml
firebase:
  apps:
    default:
      project-id: main-project
      auth:
        enabled: true
    analytics:
      project-id: analytics-project
      credentials: file:/etc/secrets/analytics.json
      firestore:
        enabled: true
```

```java
public AnalyticsService(@Qualifier("analyticsFirestore") Firestore firestore) { ... }
```

The `default` app's beans are `@Primary`, so they are injected when no qualifier is given.

Firebase app names are global to the JVM. Application contexts that are open at the same time, such as cached test
contexts, share an app when they configure it with the same properties, and the app is deleted when the last of them
closes. Configuring the same app name with different properties in two open contexts fails at startup.

### 📚 Configuration Reference

> [!NOTE]
> `<app>` is any key under `firebase.apps`. `default` is the primary app.

| Property                                              | Description                                                                                                      | Default                           |
|-------------------------------------------------------|------------------------------------------------------------------------------------------------------------------|-----------------------------------|
| `firebase.enabled`                                    | Enable Firebase auto-configuration                                                                               | `true`                            |
| `firebase.apps.<app>.name`                            | Firebase app name                                                                                                | `[DEFAULT]` for `default`, else the key |
| `firebase.apps.<app>.project-id`                      | Google Cloud project ID                                                                                          | -                                 |
| `firebase.apps.<app>.credentials`                     | Credentials JSON location, e.g. `classpath:firebase.json` or `file:/etc/firebase.json`                           | Application Default Credentials   |
| `firebase.apps.<app>.service-account-id`              | Service account email used to sign custom tokens                                                                 | -                                 |
| `firebase.apps.<app>.database-auth-variable-override` | Value of the `auth` variable in Realtime Database security rules                                                 | -                                 |
| `firebase.apps.<app>.connect-timeout`                 | HTTP connect timeout, e.g. `5s` (plain numbers are milliseconds)                                                 | SDK default                       |
| `firebase.apps.<app>.read-timeout`                    | HTTP read timeout                                                                                                | SDK default                       |
| `firebase.apps.<app>.write-timeout`                   | HTTP write timeout                                                                                               | SDK default                       |
| `firebase.apps.<app>.auth.enabled`                    | Register a `FirebaseAuth` bean                                                                                   | `false`                           |
| `firebase.apps.<app>.auth.tenant-manager.enabled`     | Register a `TenantManager` bean (works without `auth.enabled`)                                                   | `false`                           |
| `firebase.apps.<app>.db.url`                          | Realtime Database URL; registers a `FirebaseDatabase` bean when set                                             | -                                 |
| `firebase.apps.<app>.db.enabled`                      | Set to `false` to skip the `FirebaseDatabase` bean even though `db.url` is set                                   | `true`                            |
| `firebase.apps.<app>.messaging.enabled`               | Register a `FirebaseMessaging` bean                                                                              | `false`                           |
| `firebase.apps.<app>.storage.bucket`                  | Default Cloud Storage bucket (no `gs://` prefix); registers a `StorageClient` bean when set                     | -                                 |
| `firebase.apps.<app>.storage.enabled`                 | Set to `false` to skip the `StorageClient` bean even though `storage.bucket` is set                              | `true`                            |
| `firebase.apps.<app>.firestore.enabled`               | Register a `Firestore` bean                                                                                      | `false`                           |
| `firebase.apps.<app>.remote-config.enabled`           | Register a `FirebaseRemoteConfig` bean                                                                           | `false`                           |
| `firebase.apps.<app>.project-management.enabled`      | Register a `FirebaseProjectManagement` bean                                                                      | `false`                           |
| `firebase.apps.<app>.emulator.database-host`          | Realtime Database emulator `host:port`; rewrites `db.url` to the emulator, keeping its namespace                 | -                                 |
| `firebase.apps.<app>.emulator.firestore-host`         | Cloud Firestore emulator `host:port`                                                                             | -                                 |
| `firebase.resource-server.enabled`                    | Register a `JwtDecoder` that accepts Firebase ID tokens, see [Spring Security](#-spring-security)                | `false`                           |
| `firebase.resource-server.project-id`                 | Firebase project whose ID tokens are accepted                                                                    | `firebase.apps.default.project-id` |
| `firebase.resource-server.check-revoked`              | Also reject revoked tokens and disabled users; calls Firebase Auth on every request                              | `false`                           |
| `management.health.firebase.enabled`                  | Enable the Firebase health contributor                                                                           | `true`                            |

### 🔐 Spring Security

To authenticate requests with Firebase ID tokens (`Authorization: Bearer <id-token>`), add Spring Boot's OAuth2
resource server starter and enable the decoder:

```xml

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

```yaml
firebase:
  resource-server:
    enabled: true
  apps:
    default:
      project-id: <your-project-id>
```

This registers a `JwtDecoder` that checks the token's signature against Google's public keys, and checks
the claims as the [Firebase documentation](https://firebase.google.com/docs/auth/admin/verify-id-tokens#verify_id_tokens_using_a_third-party_jwt_library)
requires: issuer and audience match the project, the token has not expired, and `sub` is not empty. Verifying
tokens needs no credentials, so `firebase.resource-server.project-id` can be set without configuring any app.

Without your own `SecurityFilterChain`, Spring Boot then requires a valid token on every request. With one, enable
it there:

```java
http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
```

The authenticated principal is a `Jwt` whose subject is the Firebase user ID. To turn custom claims into
authorities, use Spring Boot's properties, for example
`spring.security.oauth2.resourceserver.jwt.authorities-claim-name=roles`.

`firebase.resource-server.check-revoked=true` also rejects revoked tokens and tokens of disabled users. It calls
the Firebase Auth backend on every request and requires the default app's `FirebaseAuth` bean
(`firebase.apps.default.auth.enabled=true`) for the same project.

> [!NOTE]
> The Auth emulator issues unsigned tokens, which this decoder rejects. Declare your own `JwtDecoder` bean
> when testing against the emulator; the Firebase decoder backs off when one exists.

### 🩺 Health check

With Spring Boot Actuator (`spring-boot-starter-actuator`) on the classpath, a `firebase` health contributor reports one
entry per `FirebaseApp` bean, keyed by bean name, e.g. `/actuator/health/firebase/defaultFirebaseApp`. Each entry is
`UP` when the app's credentials can obtain an access token, and shows the app name and project ID as details; tokens
and credentials are never included.

The check reuses a cached token while it is valid and contacts the Google token endpoint only after it expires, so a
revoked key shows up within the token lifetime (about an hour). It does not call Firestore, the Realtime Database or
other services: those calls are billed, need data-access permissions and would make frequent probes slow. Add your own
`HealthIndicator` if you need such a check. With `FIREBASE_AUTH_EMULATOR_HOST` set, the SDK uses emulator
credentials, so the check reports `UP`. Disable the contributor with `management.health.firebase.enabled=false`.

### 🧪 Firebase Emulator Suite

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

#### Testcontainers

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

### 🧭 Sample

[`samples/firebase-spring-boot-sample`](samples/firebase-spring-boot-sample) is a small runnable application with a
default and a named app, Firebase Authentication, Firestore and Realtime Database endpoints, and instructions for
running it against the Firebase Emulator Suite.

### 🔧 Customization

Declare your own `FirebaseCredentialsFactory` or `FirebaseOptionsFactory` bean to replace the defaults, for example
to load credentials from a secrets manager:

```java

@Bean
FirebaseCredentialsFactory firebaseCredentialsFactory(SecretClient secrets) {
    return properties -> {
        try (var in = secrets.read(properties.getProjectId())) {
            return GoogleCredentials.fromStream(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    };
}
```

### 🚀 GraalVM Native Image

The starter registers the native-image hints the Firebase Admin SDK needs, which ships no metadata of its own. The
Google Auth, HTTP client, Firestore and gRPC libraries ship theirs. Named apps work with ahead-of-time processing:
their beans are registered at startup from the runtime `firebase.apps.*` properties. Keep in mind:

- As with any Spring AOT build, conditions are evaluated at build time: which service beans the `default` app gets,
  and whether named apps are registered at all (at least one app must be configured under `firebase.apps` when the
  image is built).
- A `classpath:` credentials file must be included in the image, for example with
  `@ImportRuntimeHints` and `hints.resources().registerPattern("firebase.json")`; a `file:` location needs nothing.
- Your own classes that Firestore or the Realtime Database map reflectively need reflection hints, for example
  `@RegisterReflectionForBinding(MyDocument.class)`.

### 🤝 Contributing

Please see [CONTRIBUTING.md](./CONTRIBUTING.md)

### 📄 License

This project is licensed under the Apache License 2.0.

### ⚠️ Disclaimer

This project is not affiliated with or endorsed by Google Firebase or Spring.

### ⭐ Support

If you find this project useful:

- ⭐ Star the repository
- 🐛 Report issues
- 💡 Suggest features
