# Preferences

`commons-preferences` has `KeyValueStore`, a small key-value store that common code can use instead of `SharedPreferences`. It also has extensions for `SharedPreferences` that store and read objects as JSON with kotlinx.serialization.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-preferences")
}
```

See the root README for the repository setup. In a Kotlin Multiplatform module, add the same dependency to `commonMain`.

To use the JSON functions, your module also needs the `org.jetbrains.kotlin.plugin.serialization` plugin. It creates serializers for your `@Serializable` classes.

## Platforms

This is a Kotlin Multiplatform library. It has three targets: Android, `iosArm64` (devices) and `iosSimulatorArm64` (simulators on Apple Silicon). There is no target for simulators on Intel Macs.

| Code | Android | iOS |
|---|---|---|
| `KeyValueStore`, `InMemoryKeyValueStore` | yes | yes |
| `SharedPreferences.asKeyValueStore()` | yes | no |
| `userDefaultsKeyValueStore(name)` | no | yes |
| `getJson`, `putJson`, `putOrRemove` | yes | no |

You can call the platform functions from `androidMain` or `iosMain`, not from `commonMain`.

## KeyValueStore

`KeyValueStore` is in `com.raxdenstudios.commons.preferences`. It stores `String`, `Set<String>`, `Int`, `Long` and `Boolean` values.

| Function | What it does |
|---|---|
| `key in store` | Tells if there is a value under the key. |
| `getString(key)`, `getStringSet(key)` | Reads a value, or `null` if the key is missing. The set is a copy. |
| `getInt`, `getLong`, `getBoolean` `(key, default)` | Reads a value, or `default` if the key is missing. |
| `edit { }` | Writes all the changes of the block together. Returns `false` if they could not be written. |
| `observe(key, emitsOnStart)` | A `Flow<Unit>` that emits when the value of the key changes. |

Inside `edit` you have `putString`, `putStringSet`, `putInt`, `putLong`, `putBoolean` and `remove`. A `null` text or set removes the key. If the block throws, nothing is written.

Create the store in the code of each platform:

```kotlin
// androidMain
val store = context.getSharedPreferences("onboarding", Context.MODE_PRIVATE).asKeyValueStore()

// iosMain
val store = userDefaultsKeyValueStore(name = "onboarding")
```

Then use it in a data source in `commonMain`:

```kotlin
internal class OnboardingLocalDataSourceImpl(
    private val store: KeyValueStore,
    private val dispatcherProvider: DispatcherProvider,
) : OnboardingLocalDataSource {

    override fun observeCompleted(): Flow<Boolean> =
        store.observe(COMPLETED_KEY, emitsOnStart = true)
            .map { store.getBoolean(COMPLETED_KEY, false) }
            .distinctUntilChanged()
            .flowOn(dispatcherProvider.io)

    override suspend fun setCompleted(
        completedAtMillis: Long,
    ): Answer<Unit, Throwable> = withContext(dispatcherProvider.io) {
        coRunCatching {
            val isWritten = store.edit {
                putBoolean(COMPLETED_KEY, true)
                putLong(COMPLETED_AT_KEY, completedAtMillis)
            }
            check(isWritten) { "The onboarding could not be written" }
        }
    }

    private companion object {
        const val COMPLETED_KEY = "completed"
        const val COMPLETED_AT_KEY = "completed_at"
    }
}
```

Good to know:

- `edit` blocks the thread until the write ends. Call it on an IO dispatcher.
- `observe` does not emit the current value. Set `emitsOnStart = true` to also get one emission at the start. Do not use `onStart { emit(Unit) }` for this: it reads before the flow listens, so a change in between is lost.
- `observe` tells that there is a change, not the new value. Changes that arrive while the collector is busy are joined in one emission.
- Read a key with the type it was written with. On Android, another type throws a `ClassCastException`.

### Android

The store uses the same `SharedPreferences` file, keys and types. An app can move to `KeyValueStore` and keep the files of its users. Old code can use the same file at the same time.

`edit` uses `commit()`. If it returns `false`, the file and the store keep the old values. (`SharedPreferences` alone keeps the new ones in memory after a failed `commit()`, so `edit` puts the old ones back.) Until `edit` returns, readers and collectors of `observe` can already see the new values; if the write fails, `observe` can emit again with the old ones. Edits from any store over the same `SharedPreferences` instance wait for each other. A value written to the same key during a write that fails, directly in `SharedPreferences` or from one of its listeners, can be lost.

Use the store with a file from `Context.getSharedPreferences`. Each `edit` reads all the values of the file, so it is not a good fit for a `SharedPreferences` that decrypts them.

`KeyValueStore` has no function to clear the file, but your Android code can call `clear()` on the `SharedPreferences`. On API 28 and 29 `observe` does not emit then, because Android does not tell its listeners. From API 30, in apps that target API 30 or higher, it always emits.

### iOS limits

The store keeps its values in the standard `NSUserDefaults` of the app. Each key is stored as `<name>/<key>`, for example `onboarding/completed`. So stores with different names do not share values, and the keys of iOS and other libraries stay out. The name cannot be blank or have a `/`.

`NSUserDefaults` gives fewer guarantees than `SharedPreferences`:

- `edit` always returns `true`. iOS saves to disk later and does not report errors.
- `edit` does not write anything if the block throws. But then it sets the keys one by one. Another thread, or a process that dies in the middle, can see only some of the changes.
- A value of another type does not throw. Numbers and booleans are converted to each other, and to text if you read them with `getString`. Any other value of another type reads as a missing one: you get `null` or the default.
- `observe` sees the changes made in the same process, from any store with the same name. If a value changes and goes back to the old one while the collector is busy, it emits nothing.
- An app extension does not see the values: it has its own standard defaults.

### Tests and previews

`InMemoryKeyValueStore` keeps the values in memory. Call `failNextEdit()` to make the next `edit` return `false` and change nothing:

```kotlin
val store = InMemoryKeyValueStore()
store.failNextEdit()

assertTrue(dataSource.setCompleted(completedAtMillis = 0L).isFailure)
```

## JSON in SharedPreferences

These functions are only for Android. They are in `com.raxdenstudios.commons.preferences.ext`.

| Function | What it does |
|---|---|
| `SharedPreferences.getJson<T>(key, json)` | Reads a value. Returns `null` if the key is missing or the JSON is not valid. |
| `Editor.putJson(key, value, json)` | Writes a value as JSON. |
| `Editor.putOrRemove(key, value)` | Writes a `String`, or removes the key if the value is `null`. |

The `json` parameter is `Json` by default. Pass your own instance, for example `Json { ignoreUnknownKeys = true }`.

```kotlin
@Serializable
data class Settings(val theme: String, val notifications: Boolean)

val settings: Settings? = sharedPreferences.getJson<Settings>("settings")

sharedPreferences.edit()
    .putJson("settings", Settings(theme = "dark", notifications = true))
    .putOrRemove("last_hint", lastHint)
    .apply()
```

## Removed in 6.0.0

`AdvancedPreferences` (`Default`, `Private`, `Editor`) and `AdvancedPreferences.edit { }` were removed. Use `SharedPreferences` with the extensions above, or DataStore.

## See also

- [Core](../core/README.md)
