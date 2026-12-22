<img src="./docs/assets/logo.svg" alt="logo" align="right" height="96" width="96"/>

# Spring Boot Firebase Admin

[![language](https://img.shields.io/badge/Java%2017-e6892e.svg?logo=openjdk&logoColor=white)](https://github.com/justedlev/bridgewayhub)
[![framework](https://img.shields.io/badge/Spring%20Boot%20-6DB33F.svg?logo=springboot&logoColor=white)](https://docs.spring.io/spring-boot/index.html)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.justedlev/spring-boot-firebase-admin?logo=apachemaven&label=Maven%20Central)](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter)
[![license](https://img.shields.io/github/license/justedlev/spring-boot-firebase-admin?label=License)](https://github.com/justedlev/spring-boot-firebase-admin)
[![issues](https://img.shields.io/github/issues/justedlev/spring-boot-firebase-admin)](https://github.com/justedlev/spring-boot-firebase-admin/issues)
[![stars](https://img.shields.io/github/stars/justedlev/spring-boot-firebase-admin)](https://github.com/justedlev/spring-boot-firebase-admin)

### 📋 About

A lightweight and production-ready Spring Boot starter for seamless integration with Firebase Admin SDK.

This project simplifies Firebase configuration in Spring Boot applications by providing auto-configuration, sensible
defaults, and flexible credential management.

### 🍃 Spring Boot Compatibility

| Version                                                                                               | Spring Boot    | Status     |
|-------------------------------------------------------------------------------------------------------|----------------|------------|
| 0.x.x                                                                                                 | 3.5.x          | ⚠️ Beta    |
| [1.x.x](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter/1.0.0) | [2.7.x, 3.0.0) | ✅ Released |
| [2.x.x](https://central.sonatype.com/artifact/io.github.justedlev/firebase-spring-boot-starter/2.0.0) | [3.5.x, 4.0.0) | ✅ Released |
| 3.x.x                                                                                                 | \>=4.x.x       | N/A        |

### ✨ Features

- ✅ Auto-configures FirebaseApp
- ✅ Provides ready-to-use beans:
  - FirebaseAuth
  - FirebaseDatabase
  - FirebaseMessaging
  - TenantManager (opt-in)
  - FirebaseRemoteConfig (opt-in)
  - FirebaseProjectManagement (opt-in)
- ✅ Supports multiple credential sources:
  - classpath
  - filesystem
- ✅ Modular and extensible design
- ✅ Works with multi-module Spring Boot projects
- ✅ Minimal configuration required
- ✅ Opt-in Spring Security support: authenticate requests with Firebase ID tokens
- ✅ Actuator health check per `FirebaseApp` (see [Health check](#-health-check))

### 📦 Usage

#### Maven

<!-- x-release-please-start-version -->

```xml

<dependency>
    <groupId>io.github.justedlev</groupId>
    <artifactId>firebase-spring-boot-starter</artifactId>
    <version>2.0.6</version>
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
      auth:
        enabled: true
      db:
        enabled: true
      messaging:
        enabled: false
```

2. Inject Firebase beans

```java

@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {
    private final FirebaseAuth firebaseAuth;

    @GetMapping("/firebase/status")
    public String status() {
        return "Firebase initialized: " + (firebaseAuth != null);
    }
}
```

> [!TIP]
> Common startup errors (a missing or invalid `credentials` resource, unavailable Application Default Credentials, or
> one app name configured differently in two open contexts) are reported by Spring Boot failure analyzers that name
> the property to fix.

### 🔁 Multiple application contexts

Firebase app names are global to the JVM. Application contexts that are open at the same time, such as cached test
contexts, share an app when they configure it with the same properties, and the app is deleted when the last of them
closes. Configuring the same app name with different properties in two open contexts fails at startup.

### 📚 Configuration Reference

> [!WARNING]
> Property marked `*` is required

> [!NOTE]
> By default, you can use the predefined FirebaseApp properties using `firebase.apps.default.*`

| Property                                                   | Description                                                                                   | Default                                                                   |
|------------------------------------------------------------|-----------------------------------------------------------------------------------------------|---------------------------------------------------------------------------|
| `firebase.enabled`                                         | Enable Firebase integration                                                                   | `true`                                                                    |
| `firebase.apps.<app-name>.name`*                           | Unique name for the Firebase app                                                              | `[DEFAULT]`                                                               |
| `firebase.apps.<app-name>.database-auth-variable-override` | The value to use for the `auth` variable in the security rules for Realtime Database actions. | -                                                                         |
| `firebase.apps.<app-name>.database-url`                    | The Realtime Database URL to use for data storage.                                            | `https://${firebase.apps.default.project-id}-default-rtdb.firebaseio.com` |
| `firebase.apps.<app-name>.project-id`*                     | Firebase project ID                                                                           | -                                                                         |
| `firebase.apps.<app-name>.storage-bucket`                  | The full name of an existing Google Cloud Storage bucket, excluding any protocol prefixes     | -                                                                         |
| `firebase.apps.<app-name>.service-account-id`              | Service account email address string                                                          | -                                                                         |
| `firebase.apps.<app-name>.credentials`*                    | Credentials used to authenticate the SDK                                                      | `file:${user.home}/.firebase/${firebase.apps.default.project-id}.json`    |
| `firebase.apps.<app-name>.connect-timeout`                 | Connect timeout                                                                               | -                                                                         |
| `firebase.apps.<app-name>.read-timeout`                    | Read timeout                                                                                  | -                                                                         |
| `firebase.apps.<app-name>.write-timeout`                   | Write timeout                                                                                 | -                                                                         |
| `firebase.apps.<app-name>.auth.enabled`                    | Enabling FirebaseAuth bean                                                                    | `false`                                                                   |
| `firebase.apps.<app-name>.db.enabled`                      | Enabling FirebaseDatabase bean                                                                | `false`                                                                   |
| `firebase.apps.<app-name>.messaging.enabled`               | Enabling FirebaseMessaging bean                                                               | `false`                                                                   |
| `firebase.apps.<app-name>.emulator.database-host`          | Realtime Database emulator `host:port`; rewrites the database URL to the emulator, keeping its namespace | -                                                                         |
| `firebase.apps.<app-name>.emulator.firestore-host`         | Cloud Firestore emulator `host:port`                                                          | -                                                                         |
| `firebase.resource-server.enabled`                         | Register a `JwtDecoder` that accepts Firebase ID tokens, see [Spring Security](#-spring-security) | `false`                                                                   |
| `firebase.resource-server.project-id`                      | Firebase project whose ID tokens are accepted                                                 | `firebase.apps.default.project-id`                                        |
| `firebase.resource-server.check-revoked`                   | Also reject revoked tokens and disabled users; calls Firebase Auth on every request           | `false`                                                                   |
| `management.health.firebase.enabled`                       | Enable the Firebase health contributor                                                        | `true`                                                                    |
| `firebase.apps.default.auth.tenant-manager.enabled`        | Enabling TenantManager bean (works without `auth.enabled`)                                    | `false`                                                                   |
| `firebase.apps.default.remote-config.enabled`              | Enabling FirebaseRemoteConfig bean                                                            | `false`                                                                   |
| `firebase.apps.default.project-management.enabled`         | Enabling FirebaseProjectManagement bean                                                       | `false`                                                                   |

> [!TIP]
> When `firebase.apps.<app-name>.database-url` is configured,
> the `firebase.apps.<app-name>.db.enabled` property is not required.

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

#### 🐳 Testcontainers

`firebase-spring-boot-testcontainers` runs the Authentication, Realtime Database and Firestore emulators in Docker and
connects the starter to them through `@ServiceConnection`, with no Firebase CLI or environment variables needed:

<!-- x-release-please-start-version -->

### 🔐 Spring Security

To authenticate requests with Firebase ID tokens (`Authorization: Bearer <id-token>`), add Spring Boot's OAuth2
resource server starter and enable the decoder:

```xml

<dependency>
    <groupId>io.github.justedlev</groupId>
    <artifactId>firebase-spring-boot-testcontainers</artifactId>
    <version>2.0.6</version>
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
- A `FirestoreEmulatorContainer` from the Testcontainers GCloud module (`org.testcontainers:gcloud`, Google's Cloud SDK
  image) works with `@ServiceConnection` too, for Firestore only.
- Use one emulator container per application context.
- To connect without a container, or from a custom `FirebaseOptionsFactory`, define or inject a
  `FirebaseEmulatorConnectionDetails` bean.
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
