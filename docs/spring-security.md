# 🔐 Spring Security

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
