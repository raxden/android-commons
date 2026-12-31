# Android Commons

[![CI](https://github.com/raxden/android-commons/actions/workflows/ci.yml/badge.svg)](https://github.com/raxden/android-commons/actions/workflows/ci.yml)
[![Publish](https://github.com/raxden/android-commons/actions/workflows/ci_publish.yml/badge.svg)](https://github.com/raxden/android-commons/actions/workflows/ci_publish.yml)
[![codecov](https://codecov.io/gh/raxden/android-commons/branch/master/graph/badge.svg)](https://codecov.io/gh/raxden/android-commons)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Android Commons is a set of small Kotlin libraries for Android apps. Each library is separate, so an app adds only what it needs. `commons-core`, `commons-coroutines`, `commons-android-room` and `commons-preferences` are Kotlin Multiplatform libraries: they also work on iOS.

The libraries have no DI framework, no Firebase or Play SDKs and no design system. Those parts belong to android-platform.

## Libraries

| Library | What it is for |
|---|---|
| [`commons-bom`](bom/build.gradle.kts) | A Bill of Materials. It sets one version for every library. |
| [`commons-core`](libraries/core/README.md) | `Answer` result type, string, number and hash helpers. Android and iOS. |
| [`commons-android`](libraries/android/README.md) | Helpers for activities, fragments, views, intents and WorkManager. |
| [`commons-android-compose`](libraries/android-compose/README.md) | Compose helpers: text and image models, `Modifier` and padding extensions. |
| [`commons-android-room`](libraries/android-room/README.md) | `BaseDao`, a generic Room DAO interface. |
| [`commons-android-test`](libraries/android-test/README.md) | Test runner and OkHttp idling resource for instrumented tests. |
| [`commons-coroutines`](libraries/coroutines/README.md) | Safe launch, `Answer` for suspend code and `Flow`, dispatcher and scope providers. Android and iOS. |
| [`commons-coroutines-test`](libraries/coroutines-test/README.md) | Test rule, test providers and test clocks for coroutines. |
| [`commons-network`](libraries/network/README.md) | OkHttp interceptors, client factory and Retrofit helpers. |
| [`commons-pagination`](libraries/pagination/README.md) | Base classes and models for pagination. |
| [`commons-pagination-co`](libraries/pagination-co/README.md) | `CoPagination`, pagination with coroutines. |
| [`commons-permissions`](libraries/permissions/README.md) | Runtime permission requests that follow the activity lifecycle. |
| [`commons-preferences`](libraries/preferences/README.md) | `KeyValueStore`, a small key-value store for common code, and JSON helpers for `SharedPreferences`. Android and iOS. |
| [`commons-time`](libraries/time/README.md) | `java.time` extensions for epoch conversion, parsing and formatting. |

## Requirements

- Min SDK 28, target and compile SDK 36.
- Kotlin 2.3 and Java 17.
- iOS: `iosArm64` and `iosSimulatorArm64`.

## Add a library

The group is `com.raxdenstudios`. Libraries are published to `https://maven.raxdenstudios.com`. Add this repository to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven("https://maven.raxdenstudios.com") {
            name = "raxdenstudios"
            content { includeGroup("com.raxdenstudios") }
        }
        google()
        mavenCentral()
    }
}
```

Versions published before the move are still on Maven Central. Keep `mavenCentral()` in the list.

Then import the BOM and add the libraries without versions:

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))

    implementation("com.raxdenstudios:commons-core")
    implementation("com.raxdenstudios:commons-coroutines")

    testImplementation("com.raxdenstudios:commons-coroutines-test")
}
```

In a Kotlin Multiplatform module, add `commons-core`, `commons-coroutines`, `commons-android-room` and `commons-preferences` to `commonMain`. Use the same names: Gradle picks the Android or the iOS artifact. See [Publishing](docs/publishing.md#kotlin-multiplatform-libraries).

The latest BOM version is the newest tag of this repository. The current number is also in [`bom/version.properties`](bom/version.properties).

## Build and test

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew testDebugUnitTest coverageReport
./gradlew compileKotlinIosArm64 compileKotlinIosSimulatorArm64
```

`assembleDebug` does not build the Kotlin Multiplatform libraries for iOS. The last command does.

## More pages

- [Publishing and releases](docs/publishing.md): how a release works, and the repository settings it needs.
- [CI workflows](docs/workflows.md): what each GitHub workflow does.
- [Build logic](build-logic/README.md): Gradle convention plugins shared by all repositories.
- [GitHub configuration](.github/workflows/README.md): secrets and variables for the workflows.

## License

Apache License 2.0. See [LICENSE.txt](LICENSE.txt).
