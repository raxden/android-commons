# Android Commons

[![CI](https://github.com/raxden/android-commons/actions/workflows/ci.yml/badge.svg)](https://github.com/raxden/android-commons/actions/workflows/ci.yml)
[![Publish](https://github.com/raxden/android-commons/actions/workflows/ci_publish.yml/badge.svg)](https://github.com/raxden/android-commons/actions/workflows/ci_publish.yml)
[![codecov](https://codecov.io/gh/raxden/android-commons/branch/master/graph/badge.svg)](https://codecov.io/gh/raxden/android-commons)
[![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-bom.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-bom)
[![API](https://img.shields.io/badge/API-28%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=28)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

A comprehensive collection of modular Android libraries providing utilities, extensions, and common functionality for modern Android development.

## 📋 Overview

Android Commons is a curated set of libraries designed to accelerate Android development by providing reusable components and utilities. Each module is independent, allowing you to include only what you need, keeping your app size minimal.

### ✨ Key Features

- 🎯 **Modular Architecture** - Include only the modules you need
- 🚀 **Modern Android** - Built with Kotlin, Coroutines, and Jetpack Compose
- 🧪 **Tested** - Unit tests with coverage reported to Codecov
- 📦 **Small Footprint** - Minimal dependencies per module
- 🔄 **Active Maintenance** - Regular updates and improvements

## 📚 Available Modules

| Module | Description | Documentation | Latest Version |
|--------|-------------|---------------|----------------|
| **Bill of Materials** |
| `commons-bom` | BOM for version management | - | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-bom.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-bom) |
| **Core & Android** |
| `commons-core` | Core utilities and extensions | [📖 Docs](libraries/core/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-core.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-core) |
| `commons-android` | Android-specific utilities and extensions | [📖 Docs](libraries/android/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-android.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-android) |
| `commons-android-compose` | Jetpack Compose utilities | [📖 Docs](libraries/android-compose/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-android-compose.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-android-compose) |
| `commons-android-test` | Android testing utilities | [📖 Docs](libraries/android-test/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-android-test.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-android-test) |
| **Storage (Room)** |
| `commons-android-room` | Room `BaseDao` helpers | [📖 Docs](libraries/android-room/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-android-room.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-android-room) |
| **Async & Concurrency** |
| `commons-coroutines` | Kotlin Coroutines extensions | [📖 Docs](libraries/coroutines/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-coroutines.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-coroutines) |
| `commons-coroutines-test` | Coroutines testing utilities | [📖 Docs](libraries/coroutines-test/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-coroutines-test.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-coroutines-test) |
| **Networking** |
| `commons-network` | Network utilities and interceptors | [📖 Docs](libraries/network/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-network.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-network) |
| **Pagination** |
| `commons-pagination` | Base pagination framework | [📖 Docs](libraries/pagination/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-pagination.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-pagination) |
| `commons-pagination-co` | Coroutines-based pagination | [📖 Docs](libraries/pagination-co/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-pagination-co.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-pagination-co) |
| **Permissions** |
| `commons-permissions` | Runtime permissions management | [📖 Docs](libraries/permissions/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-permissions.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-permissions) |
| **Storage** |
| `commons-preferences` | `SharedPreferences` JSON extensions (kotlinx.serialization) | [📖 Docs](libraries/preferences/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-preferences.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-preferences) |
| **Date & Time** |
| `commons-time` | `java.time` date/time extensions (no init needed) | [📖 Docs](libraries/time/README.md) | [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-time.svg?label=version)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-time) |

## 🎯 Scope

Commons holds app-agnostic utilities with no DI framework, no Firebase/Play SDKs and no opinionated UI/design system. Framework pieces (DI, use case contracts, `Failure`, screen framework, theme) belong in android-platform.

### Removed modules

`commons-threetenabp`, `commons-threetenabp-test` (use `commons-time`) and `commons-android-binding` were removed; last published versions remain on Maven Central.

### Removed APIs

Unused public APIs were removed in the next major version of each module. Each module README lists them, with the suggested replacement, in its "Removed in" section.

## 🚀 Getting Started

### Requirements

- **Min SDK**: 28 (Android 9)
- **Target SDK**: 36 (Android 16)
- **Compile SDK**: 36
- **Kotlin**: 2.3+
- **Java**: 17

### Installation

#### Using BOM (Bill of Materials) 🎯

The **Bill of Materials (BOM)** manages all library versions automatically, ensuring compatibility between modules.

**Latest BOM version:** [![Maven Central](https://img.shields.io/maven-central/v/com.raxdenstudios/commons-bom.svg)](https://central.sonatype.com/artifact/com.raxdenstudios/commons-bom)

```kotlin
dependencies {
    // Import the BOM with the latest version (check badge above)
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    
    // Add modules without specifying versions
    implementation("com.raxdenstudios:commons-core")
    implementation("com.raxdenstudios:commons-android")
    implementation("com.raxdenstudios:commons-android-compose")
    implementation("com.raxdenstudios:commons-android-room")
    implementation("com.raxdenstudios:commons-coroutines")
    implementation("com.raxdenstudios:commons-network")
    implementation("com.raxdenstudios:commons-pagination")
    implementation("com.raxdenstudios:commons-pagination-co")
    implementation("com.raxdenstudios:commons-permissions")
    implementation("com.raxdenstudios:commons-preferences")
    implementation("com.raxdenstudios:commons-time")
    
    // Testing modules
    testImplementation("com.raxdenstudios:commons-coroutines-test")
    testImplementation("com.raxdenstudios:commons-android-test")
}
```

**Benefits of using BOM:**
- ✅ No need to specify versions for each module
- ✅ Guaranteed compatibility between all modules
- ✅ Easier updates - just change the BOM version
- ✅ Prevents version conflicts

## 📦 Publishing and using the libraries

Artifacts are published to our own Maven repository, `https://maven.raxdenstudios.com` (Cloudflare R2). Add it to the consumer's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        // RaxdenStudios libraries are published to our own Maven repo (Cloudflare R2).
        // Maven Central stays as a fallback for versions published there before the migration.
        maven("https://maven.raxdenstudios.com") {
            name = "raxdenstudios"
            content { includeGroup("com.raxdenstudios") }
        }
        google()
        mavenCentral()
    }
}
```

- Published versions are immutable: a version is never overwritten, a fix ships as a new version.
- Older versions remain available on Maven Central (see the badges above).
- To check a publication locally, run `./gradlew <module>:publishAllPublicationsToStagingRepository` (for example `./gradlew :bom:publishAllPublicationsToStagingRepository`). The artifacts are written to `build/staging-repo`.

## 🧪 Testing

Run the unit tests with:

```bash
./gradlew testDebugUnitTest
```

For coverage reports:

```bash
./gradlew testDebugUnitTest coverageReport
```

## 📖 Documentation

Detailed documentation for each module is available in their respective directories:

- [Core](libraries/core/README.md)
- [Android](libraries/android/README.md)
- [Android Compose](libraries/android-compose/README.md)
- [Android Test](libraries/android-test/README.md)
- [Android Room](libraries/android-room/README.md)
- [Coroutines](libraries/coroutines/README.md)
- [Coroutines Test](libraries/coroutines-test/README.md)
- [Network](libraries/network/README.md)
- [Pagination](libraries/pagination/README.md)
- [Pagination Coroutines](libraries/pagination-co/README.md)
- [Permissions](libraries/permissions/README.md)
- [Preferences](libraries/preferences/README.md)
- [Time](libraries/time/README.md)

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## ⚙️ CI/CD

| Workflow | Trigger | Description |
|---|---|---|
| `ci.yml` | Pull Request | Runs checkstyle, build, and unit tests, plus a dry run of the Maven R2 publication |
| `ci_publish.yml` | Push to `master`, manual | One release per run: bumps module and BOM versions, publishes to `maven.raxdenstudios.com`, then pushes the bumps and the BOM tag |
| `ci_bump.yml` | Manual | Bumps module versions manually |
| `ci_reports.yml` | Push to `master` | Generates and uploads coverage reports to Codecov |

### Releases (Maven repo on Cloudflare R2)

Libraries are published to `https://maven.raxdenstudios.com` (Cloudflare R2) by the shared action
`raxden/android-github-actions/publish_maven_r2@master`. Maven Central is no longer used for new versions.

GitHub secrets and variables used by `ci_publish.yml`:

| Kind | Name | Used for |
|---|---|---|
| Secret | `CLOUDFLARE_R2_ACCESS_KEY_ID`, `CLOUDFLARE_R2_SECRET_ACCESS_KEY` | R2 API token (Object Read & Write, scoped to the bucket) |
| Variable | `CLOUDFLARE_R2_ACCOUNT_ID`, `CLOUDFLARE_R2_BUCKET` | R2 S3 endpoint and bucket (`raxdenstudios-maven`) |
| Secret | `SIGNING_KEY`, `SIGNING_KEY_ID`, `SIGNING_PASSWORD` | GPG signing of the artifacts |
| Secret | `SSH_PRIVATE_KEY` | Deploy key used to push the bump commits and the tag |
| Variable | `CI_GIT_USER_NAME`, `CI_GIT_USER_EMAIL` | Author of the bump commits |
| Variable / secret | `CI_CONVENTION_REPOSITORY` / `CI_CONVENTION_PAT` | `repository_dispatch` (`update-commons-bom`) to android-convention |

How a release works (one per merge to `master` that changes library modules, modules and BOM together):

1. Checkstyle, build and unit tests run on the changed modules.
2. The `release` job bumps the changed modules and the BOM locally. The bump type comes from the PR title
   (`[Major]` major, `[Feature]` minor, anything else patch; e.g. `[Feature] Minor: ...` bumps the minor).
3. The signed artifacts are built into a staging repo and uploaded to R2, the BOM last, and `maven-metadata.xml` is regenerated.
4. Only after a successful publication, the bump commits and the BOM tag (bare version, e.g. `3.1.0`) are pushed
   atomically, so `master` never carries bumped versions that were not published.
5. `update-commons-bom` is sent to android-convention with the new BOM version.

Published versions are immutable: if a version already exists in the bucket the release fails before uploading anything.
To fix a published artifact, ship a new version. A run that died half way (no `.pom` uploaded yet for a version) can simply be re-run.

Republish or recover with *Run workflow* on `ci_publish.yml`:

| Input | Description |
|---|---|
| `modules` | JSON array of modules to publish (e.g. `[":libraries:core"]`), `all`, or empty for auto-detect |
| `module-bump` | `auto` (from the title of the last commit/PR), `none` (publish the current version), `patch`, `minor`, `major` |
| `bom-bump` | Same for the BOM |
| `bom-module` | BOM module path (default `:bom`) |

Example: `modules=[":libraries:core"]`, `module-bump=none`, `bom-bump=minor` publishes that module at its current version
(if it is not on R2 yet) plus a new minor version of the BOM.

## 📄 License

```
Copyright 2015 Ángel Gómez

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
