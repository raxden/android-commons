# Android

`commons-android` has helpers for activities, fragments, views, intents, audio, WorkManager and ViewModels. It depends on `commons-core` and `commons-coroutines`.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-android")
}
```

The module exposes `appcompat`, `work-runtime-ktx`, `fragment-ktx` and `kotlinx-coroutines-android` as `api` dependencies. It does not expose `material` or `swiperefreshlayout`. Declare them in your own module if you need them.

## What is inside

| Area | Main names | Page |
|---|---|---|
| System info and intents | `Context` helpers, `SDK`, `Network`, `IntentFactory`, `StringProvider`, `PendingIntentFlags` | [System and intents](docs/system-and-intents.md) |
| Lifecycle and background work | `ActivityHolder`, `ActivityLifecycleCallbacksAdapter`, `goAsync`, `MonotonicClock`, `WorkManager` and `ViewModel` helpers | [Lifecycle and background](docs/lifecycle-and-background.md) |
| Screens and views | `Activity`, `Fragment`, `View` and `SavedStateHandle` extensions | [Screens and views](docs/screens-and-views.md) |
| Audio | `HeadphonesConnectionObserver` | below |
| Removed APIs | Old helpers and what to use now | [Removed APIs](docs/removed-apis.md) |

## Audio

`HeadphonesConnectionObserver` is in `com.raxdenstudios.commons.android.audio`. Its `observeConnectionChanges()` returns a `Flow<Boolean>`. It emits `true` when a headphone-like output connects and `false` when one disconnects. It emits only changes.

```kotlin
HeadphonesConnectionObserverImpl(applicationContext)
    .observeConnectionChanges()
    .collect { connected -> updateAudioRoute(connected) }
```

## See also

- [Coroutines](../coroutines/README.md)
- [Permissions](../permissions/README.md)
- [Android Compose](../android-compose/README.md)
