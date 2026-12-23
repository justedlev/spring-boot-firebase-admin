# 🩺 Health check

With Spring Boot Actuator (`spring-boot-starter-actuator`) on the classpath, a `firebase` health contributor reports one
entry per `FirebaseApp` bean, keyed by bean name, e.g. `/actuator/health/firebase/defaultFirebaseApp`. Each entry is
`UP` when the app's credentials can obtain an access token, and shows the app name and project ID as details; tokens
and credentials are never included.

The check reuses a cached token while it is valid and contacts the Google token endpoint only after it expires, so a
revoked key shows up within the token lifetime (about an hour). It does not call Firestore, the Realtime Database or
other services: those calls are billed, need data-access permissions and would make frequent probes slow. Add your own
`HealthIndicator` if you need such a check. With `FIREBASE_AUTH_EMULATOR_HOST` set, the SDK uses emulator
credentials, so the check reports `UP`. Disable the contributor with `management.health.firebase.enabled=false`.
