# Preferences

`commons-preferences` adds extensions to `SharedPreferences`. They store and read objects as JSON with kotlinx.serialization.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-preferences")
}
```

Your module also needs the `org.jetbrains.kotlin.plugin.serialization` plugin. It creates serializers for your `@Serializable` classes.

## API

The functions are in `com.raxdenstudios.commons.preferences.ext`.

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
