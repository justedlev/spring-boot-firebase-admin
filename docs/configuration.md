# 📚 Configuration

## Multiple apps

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

## Property reference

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
| `firebase.resource-server.enabled`                    | Register a `JwtDecoder` that accepts Firebase ID tokens, see [Spring Security](spring-security.md)                | `false`                           |
| `firebase.resource-server.project-id`                 | Firebase project whose ID tokens are accepted                                                                    | `firebase.apps.default.project-id` |
| `firebase.resource-server.check-revoked`              | Also reject revoked tokens and disabled users; calls Firebase Auth on every request                              | `false`                           |
| `management.health.firebase.enabled`                  | Enable the Firebase health contributor                                                                           | `true`                            |

## Customization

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
