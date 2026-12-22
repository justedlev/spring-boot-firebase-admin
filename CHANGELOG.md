# 📦 Changelog

All notable changes to this project will be documented in this file.

This project uses **[Conventional Commits](https://www.conventionalcommits.org/)** and is powered by *
*[release-please](https://github.com/googleapis/release-please)**.

## [1.1.0](https://github.com/justedlev/spring-boot-firebase-admin/compare/v1.0.4...v1.1.0) (2026-12-22)


### 🚀 Features

* add Actuator health contributor for Firebase apps ([9b4edc9](https://github.com/justedlev/spring-boot-firebase-admin/commit/9b4edc903c124516467a2ae3807c0df6cb77ac01))
* add Actuator health contributor for Firebase apps (1.x) ([5754be0](https://github.com/justedlev/spring-boot-firebase-admin/commit/5754be03193b2dca8caafc9ec9ca65da603d60a7))
* add failure analyzers for common Firebase startup errors ([6598ad6](https://github.com/justedlev/spring-boot-firebase-admin/commit/6598ad669d0b2116573e6a0019e350abddc336a7))
* add failure analyzers for common Firebase startup errors (1.x) ([30d95db](https://github.com/justedlev/spring-boot-firebase-admin/commit/30d95dbeea31af5761d81b53febe5eb9a7fcf372))
* add opt-in Remote Config, Project Management and TenantManager beans ([42a06ab](https://github.com/justedlev/spring-boot-firebase-admin/commit/42a06ab8329aba0e276e69b698eb8e8318e46a02))
* add opt-in Remote Config, Project Management and TenantManager beans (1.x) ([e7513c8](https://github.com/justedlev/spring-boot-firebase-admin/commit/e7513c848c936c51f5db4937a36524efd0b7c9ae))
* authenticate requests with Firebase ID tokens via Spring Security ([6cc870e](https://github.com/justedlev/spring-boot-firebase-admin/commit/6cc870e06db2e25dd2359ef0fe699da883daa030))
* authenticate requests with Firebase ID tokens via Spring Security (1.x) ([7a65521](https://github.com/justedlev/spring-boot-firebase-admin/commit/7a65521eae335dd6d7c59eda789fec6e924bdeb1))
* configure Realtime Database and Firestore emulator hosts via properties ([797835e](https://github.com/justedlev/spring-boot-firebase-admin/commit/797835e125db21d241f8eb5af13ceeaf5ca4ca52))
* configure Realtime Database and Firestore emulator hosts via properties (1.x) ([bd234c0](https://github.com/justedlev/spring-boot-firebase-admin/commit/bd234c0c1a67e4add2343d581fd8c4a498f1b691))


### 📚 Documentation

* wrap annotation names in backticks in the 1.x changelog ([2f96797](https://github.com/justedlev/spring-boot-firebase-admin/commit/2f967974f8ed8ca869dcde5ced0710d161d83bf4))
* wrap annotation names in backticks in the changelog ([b59cf40](https://github.com/justedlev/spring-boot-firebase-admin/commit/b59cf409fb374021799550aa37da0f138bd8e7b5))

## [1.0.4](https://github.com/justedlev/spring-boot-firebase-admin/compare/v1.0.3...v1.0.4) (2026-12-16)


### 🐛 Bug Fixes

* use fully qualified `@lombok.Builder` for Lombok 1.18.48 ([1894e75](https://github.com/justedlev/spring-boot-firebase-admin/commit/1894e7508b724ba499e4036e212e231b79b28d21)), closes [#125](https://github.com/justedlev/spring-boot-firebase-admin/issues/125)
* use fully qualified `@lombok.Builder` for Lombok 1.18.48 (1.x) ([896d943](https://github.com/justedlev/spring-boot-firebase-admin/commit/896d9436e04e56f75da3bba34e00a58430bdce5b))

## [1.0.3](https://github.com/justedlev/spring-boot-firebase-admin/compare/v1.0.2...v1.0.3) (2026-12-14)


### 🐛 Bug Fixes

* share FirebaseApp between open application contexts ([3b040fd](https://github.com/justedlev/spring-boot-firebase-admin/commit/3b040fd4221eca5406a2fcdec60823f3506eb4ea))
* share FirebaseApp between open application contexts (1.x) ([57dae24](https://github.com/justedlev/spring-boot-firebase-admin/commit/57dae246c03168d31b92a0175b3c1831edd18584))

## [1.0.2](https://github.com/justedlev/spring-boot-firebase-admin/compare/v1.0.1...v1.0.2) (2026-10-24)


### 🐛 Bug Fixes

* publish the starter as a jar ([a65ff9f](https://github.com/justedlev/spring-boot-firebase-admin/commit/a65ff9f0863fa1182bb208f53c249598203f3302))
* publish the starter as a jar (1.x) ([c4939a3](https://github.com/justedlev/spring-boot-firebase-admin/commit/c4939a3b9be4b7c72f6f8ef29ab33345c94c3125))


### 📚 Documentation

* remove duplicated 1.0.0 changelog entry ([1bf66b5](https://github.com/justedlev/spring-boot-firebase-admin/commit/1bf66b5bece3db9778cbb6fcddc5cd80ca1fa939))
* remove duplicated 1.0.0 changelog entry ([1c8749f](https://github.com/justedlev/spring-boot-firebase-admin/commit/1c8749ffe8d00405334b5c57e556814372e56b78))


### ⚙️ Build

* publish Central deployments automatically ([85d128d](https://github.com/justedlev/spring-boot-firebase-admin/commit/85d128db7596478a39dd0c18905aa14282d5daef))

## [1.0.1](https://github.com/justedlev/spring-boot-firebase-admin/compare/v1.0.0...v1.0.1) (2026-10-13)


### 🐛 Bug Fixes

* register auto-configuration under the name Spring Boot loads ([f3e8c80](https://github.com/justedlev/spring-boot-firebase-admin/commit/f3e8c8014f40735a685f5bc14758d3aa86684cb4))
* register auto-configuration under the name Spring Boot loads ([8251e88](https://github.com/justedlev/spring-boot-firebase-admin/commit/8251e88689f193a59337b4c56ebd08f43c0e278f))

## [1.0.0](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.2.1...v1.0.0) (2026-06-16)


### 🚀 Features

* optimize for spring boot v2 ([dc95355](https://github.com/justedlev/spring-boot-firebase-admin/commit/dc95355560a41320d19a2aa0bc2e585e381b05cb))

## [0.2.1](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.2.0...v0.2.1) (2026-06-07)


### 🐛 Bug Fixes

* **build:** remove extra `spring-boot.version` property ([f7b815e](https://github.com/justedlev/spring-boot-firebase-admin/commit/f7b815eb511eb48d3f97e48be91a2c372c4babd6))


### ⚙️ Build

* **deps:** bump com.google.firebase:firebase-admin from 9.8.0 to 9.9.0 ([797922b](https://github.com/justedlev/spring-boot-firebase-admin/commit/797922b128b51bc6ecac1d2a066876e3eaece002))
* **deps:** bump org.springframework.boot:spring-boot-dependencies from 3.5.0 to 3.5.14 ([2c34e9d](https://github.com/justedlev/spring-boot-firebase-admin/commit/2c34e9d14dc9f16a037552adc99fedd034272365))
* **deps:** com.google.firebase-firebase-admin from 9.8.0 to 9.9.0 ([d199b7b](https://github.com/justedlev/spring-boot-firebase-admin/commit/d199b7b321064abe1c7622c3e7b981e3f0cd2870))
* **deps:** org.springframework.boot:spring-boot-dependencies from 3.5.0 to 3.5.14 ([3786c00](https://github.com/justedlev/spring-boot-firebase-admin/commit/3786c001588f894c5108a2c8aec92c4346ec8e5d))

## [0.2.0](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.1.0...v0.2.0) (2026-06-06)


### 🚀 Features

* **config:** add beans init ([41bdef4](https://github.com/justedlev/spring-boot-firebase-admin/commit/41bdef45b86da0d6b07f00e8e90f27afe579109f))
* **config:** use google application default creds on empty property ([8dbb323](https://github.com/justedlev/spring-boot-firebase-admin/commit/8dbb3232dfbde8772c62a2d35071416b7ac17f80))


### 🐛 Bug Fixes

* **config:** fail on NPE ([0f8cbba](https://github.com/justedlev/spring-boot-firebase-admin/commit/0f8cbbae6637829a964e4fa4ad91a3fb550f16e2))


### ♻️ Refactoring

* add `@lombok.Builder.Default` on fields ([8e048b1](https://github.com/justedlev/spring-boot-firebase-admin/commit/8e048b1f44c09d019672bace4fd3fbd9c82f8bca))
* **config:** improve code ([570ae7f](https://github.com/justedlev/spring-boot-firebase-admin/commit/570ae7fd8f296ad1764b3802250f9a0e2adf5edd))
* **config:** remove unused `io.github.justedlev.firebase.config.FirebaseConfigurationProperties#setDefaultApp` method ([000fcbe](https://github.com/justedlev/spring-boot-firebase-admin/commit/000fcbecfce9424ebe8db84b43eb9bb28158b6ff))
* **config:** rename .imports ([1053e86](https://github.com/justedlev/spring-boot-firebase-admin/commit/1053e863c8b4f0e8abc1e58a445afa8bebca6190))
* **config:** use `gcloud` default cred path ([14370f3](https://github.com/justedlev/spring-boot-firebase-admin/commit/14370f39bee8a5116dcd39ab30815cc31f1acdc7))


### 📚 Documentation

* update README.md ([dde1b41](https://github.com/justedlev/spring-boot-firebase-admin/commit/dde1b412603b04e3a1eba7f8cc1635ffbd1338db))
* update README.md ([b5eb89f](https://github.com/justedlev/spring-boot-firebase-admin/commit/b5eb89f645798fd3bab5a7561ce195cc4a9dc316))
* Update README.md ([50d4fc1](https://github.com/justedlev/spring-boot-firebase-admin/commit/50d4fc1db02f5f84806c2b143ff1e8264ca0b897))

## [0.1.0](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.0.1...v0.1.0) (2026-04-14)


### 🚀 Features

* **config:** add more condition on bean creation ([7a3b07c](https://github.com/justedlev/spring-boot-firebase-admin/commit/7a3b07c1116bb1482a3d832d745a32275bdb59a7))
* **propertis:** add auth property ([4a090fb](https://github.com/justedlev/spring-boot-firebase-admin/commit/4a090fb3985157f1f490dbb6948d524ae4d8db5e))
* **propertis:** add db property ([8777450](https://github.com/justedlev/spring-boot-firebase-admin/commit/8777450411d72c36e350913677a72e52b9b3c725))
* **propertis:** add messaging property ([a3e2bf6](https://github.com/justedlev/spring-boot-firebase-admin/commit/a3e2bf6c52da92d9d019d462ac541b15c1be8b47))


### 🐛 Bug Fixes

* **config:** add matchIfMissing on FirebaseDatabase bean creation ([c7fe002](https://github.com/justedlev/spring-boot-firebase-admin/commit/c7fe002a6fd9750b1cecf0fc95878717fe67f72f))


### ♻️ Refactoring

* **config:** change primitive to wrapper ([30322bb](https://github.com/justedlev/spring-boot-firebase-admin/commit/30322bb75c27b041a919499fab2c96d04fa18811))


### 📚 Documentation

* update README.md and add CONTRIBUTING.md ([9c32ae7](https://github.com/justedlev/spring-boot-firebase-admin/commit/9c32ae7cc047aa067233333283105ca39dedc13d))


### 🧪 Tests

* add more tests ([fffd2ff](https://github.com/justedlev/spring-boot-firebase-admin/commit/fffd2ff6d3e968b587602a7a89ceaaaa9e6e2c58))
* update `FirebaseAutoConfigurationTest.java` ([6ad8395](https://github.com/justedlev/spring-boot-firebase-admin/commit/6ad839507b28824c952b5a9ea50db9186191f525))

## 0.0.1 (2026-04-13)


### 🧹 Chores

* release 0.0.1 ([154bfd5](https://github.com/justedlev/spring-boot-firebase-admin/commit/154bfd5b34f58c945b21393f0664f99089b15a7b))

## [0.0.3](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.0.2...v0.0.3) (2026-04-13)

### ⚙️ Build

* **maven:** fix incorrect dependency
  usage ([90315ff](https://github.com/justedlev/spring-boot-firebase-admin/commit/90315ff9fb9941302ac4312e4d1882029cbdbcd5))

## [0.0.2](https://github.com/justedlev/spring-boot-firebase-admin/compare/v0.0.1...v0.0.2) (2026-04-13)

### 🐛 Bug Fixes

* **config:** `@Builder` will ignore the initializing expression
  entirely ([e590985](https://github.com/justedlev/spring-boot-firebase-admin/commit/e5909853d48cc7c3f563712228351093fe13cc8b))
* **config:** NPE on FirebaseOptions
  insert ([55987cf](https://github.com/justedlev/spring-boot-firebase-admin/commit/55987cf979bd124f06e882d811c4b1e631f60ce1))

### 🧪 Tests

* **config:** fix test scope
  config ([cff72e6](https://github.com/justedlev/spring-boot-firebase-admin/commit/cff72e6077a0e611ccaf5eabc65417a26befe2ad))

### ⚙️ Build

* **maven:** exclude `commons-logging:commons-logging` from
  `com.google.firebase:firebase-admin` ([a047992](https://github.com/justedlev/spring-boot-firebase-admin/commit/a0479923939e6aacdd3f333368ff8a98d2ff2791))
* **maven:** remove unused
  dependency ([3a9e4f1](https://github.com/justedlev/spring-boot-firebase-admin/commit/3a9e4f1c03b1b904914f7e4249c7263d4696021d))

## 0.0.1 (2026-04-12)

### 🚀 Features

* add base
  implementation ([7e670d7](https://github.com/justedlev/spring-boot-firebase-admin/commit/7e670d7bba2fd26d65186adaafe116f1dc4fb451))
* **config:** add
  `lombok.config` ([1dc8936](https://github.com/justedlev/spring-boot-firebase-admin/commit/1dc89363b123b2b51b9e341dd60936be5795cb59))

### 🧹 Chores

* **github:** add issue and pr
  templates ([497715a](https://github.com/justedlev/spring-boot-firebase-admin/commit/497715a1bfc284ce2ae689a0d051b975e0f181c7))
* initial
  commit ([9309337](https://github.com/justedlev/spring-boot-firebase-admin/commit/93093375d274b885e2d5ce648aec9138288b3963))

### 🔧 CI/CD

* **github:** add `assignee`
  workflow ([09e6d78](https://github.com/justedlev/spring-boot-firebase-admin/commit/09e6d78603ff12434a8a0fddb63d98684a897ad1))
* **github:** add `dependabot`
  workflow ([e0164f1](https://github.com/justedlev/spring-boot-firebase-admin/commit/e0164f10f46c04fd3184b319947c8bcbe817274d))
* **github:** add `release-please`
  workflow ([8b5cd14](https://github.com/justedlev/spring-boot-firebase-admin/commit/8b5cd14d65c044dc324bc9850c8765faa459e503))
* **github:** add auto labeler
  workflow ([8ede9e8](https://github.com/justedlev/spring-boot-firebase-admin/commit/8ede9e861e866cdd1a9be21a62bcc11cae90d33f)),
  closes [#3](https://github.com/justedlev/spring-boot-firebase-admin/issues/3)

### ⚙️ Build

* **mvn:** add
  `pom.xml` ([5415349](https://github.com/justedlev/spring-boot-firebase-admin/commit/54153499f5eeb6d7406176d07513a062b3a75449))
* **mvn:** add maven
  wrapper ([f7c8f18](https://github.com/justedlev/spring-boot-firebase-admin/commit/f7c8f18d034861a83c98881c228d25f3ee5cdc01))

## [Unreleased]

_Changes that are in progress but not yet released._

<!-- RELEASE PLEASE INSERT CHANGELOG HERE -->
