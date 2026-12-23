# 🚀 GraalVM Native Image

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
