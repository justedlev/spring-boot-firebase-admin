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
- ✅ Actuator health check per `FirebaseApp` (see [Health check](docs/health-check.md))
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

### 📚 Documentation

| Guide                                      | Contents                                                              |
|--------------------------------------------|-----------------------------------------------------------------------|
| [Configuration](docs/configuration.md)     | Multiple apps, property reference, custom credentials and options     |
| [Spring Security](docs/spring-security.md) | Authenticating requests with Firebase ID tokens                       |
| [Health check](docs/health-check.md)       | Actuator health contributor                                           |
| [Testing](docs/testing.md)                 | Firebase Emulator Suite and Testcontainers `@ServiceConnection`       |
| [Native image](docs/native-image.md)       | GraalVM native image support and limitations                          |
| [Changelog](CHANGELOG.md)                  | Release history                                                       |

### 🧭 Sample

[`samples/firebase-spring-boot-sample`](samples/firebase-spring-boot-sample) is a small runnable application with a
default and a named app, Firebase Authentication, Firestore and Realtime Database endpoints, and instructions for
running it against the Firebase Emulator Suite.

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
