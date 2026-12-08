# Core

`commons-core` has Kotlin and JVM helpers with no Android dependency. It has the `Answer` result type, string and number helpers, and hash functions.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-core")
}
```

See the root README for the repository setup.

## Answer

`Answer<T, E>` is a result type. It is either `Answer.Success(value)` or `Answer.Failure(value)`. Both have `isSuccess` and `isFailure`.

The functions below are in `com.raxdenstudios.commons.core.ext`.

| Function | What it does |
|---|---|
| `T.runCatching { }` | Runs the block. Returns `Success`, or `Failure` with the `Throwable`. |
| `then { }` | Maps the success value. |
| `thenFailure { }` | Maps the failure value. |
| `flatMap { }` | Maps the success value to another `Answer`. |
| `combine(other) { a, b -> }` | Joins two successes. The first failure wins. |
| `onSuccess { }` / `onFailure { }` | Runs a side effect. Returns the same `Answer`. |
| `fold(onSuccess, onFailure)` | Runs one of two callbacks. |
| `getValueOrNull()` | The success value, or `null`. |
| `getValueOrDefault(default)` | The success value, or `default`. |

`runCatching` rethrows `CancellationException`. This keeps coroutine cancellation working.

```kotlin
val answer: Answer<Int, Throwable> = "42".runCatching { toInt() }

answer
    .then { number -> number * 2 }
    .onFailure { error -> println(error.message) }
    .getValueOrDefault(0)   // 84
```

## NetworkError

`NetworkError<T>` is a sealed interface for network failures. Each case has `message` and `body`.

- `Client` (with `code`): an HTTP 4xx answer.
- `Server` (with `code`): an HTTP 5xx answer.
- `Network`: the request did not reach the server.
- `Unknown` (with an optional `code`): any other error.

## DataMapper

`DataMapper<E, T>` is an abstract class. Implement `transform(source: E): T`. You also get `transform(source: List<E>): List<T>`.

```kotlin
class UserMapper : DataMapper<UserDto, User>() {
    override fun transform(source: UserDto) = User(name = source.name)
}
```

## Strings

All are in `com.raxdenstudios.commons.core.ext`.

| Function | Result |
|---|---|
| `removeDiacritics()` | `"Canción"` becomes `"Cancion"`. |
| `alphanumericOnly()` | Keeps ASCII letters and digits only. |
| `collapseWhitespace()` | Trims and joins runs of spaces into one. |
| `toFlagEmoji()` | Flag for a two-letter ISO code. Returns `""` for other input. |
| `toDisplayCountry(locale)` | Country name, or `null` if the code is not valid. |
| `capitalized(locale)` | Upper-cases the first character. |
| `toDouble(locale)` | Parses a number written in the format of `locale`. Returns `0.0` if it fails. |
| `toMD5()`, `toSHA256()`, `toSHA512()` | Hash as a hex string. |
| `String?.orDefault(default)` | The value, or `default` (empty by default). |

`String.EMPTY` is an empty string. `alphanumericOnly()` also drops non-ASCII letters, so call `removeDiacritics()` first.

```kotlin
"Canción".removeDiacritics().alphanumericOnly()  // "Cancion"
"ES".toDisplayCountry(Locale.US)                 // "Spain"
"1.234,5".toDouble(Locale.GERMANY)               // 1234.5
```

## Numbers and booleans

- `Int?.orDefault()`, `Long?.orDefault()`, `Double?.orDefault()`, `Float?.orDefault()`, `Short?.orDefault()`, `Byte?.orDefault()`: the value, or zero.
- `Int.ZERO`, `Long.ZERO`, `Double.ZERO` (and the same for the other types): constants.
- `Boolean?.orDefault(default = false)`.
- `Double.toString(locale, minimumFractionDigits = 3, maximumFractionDigits = 3)`: formats the number for a locale.

## Lists and types

`List<T>.filterByQuery(query, ignoreCase = true) { item -> text }` keeps the items whose text contains `query`. A blank query returns the list unchanged.

`Any` has helpers for safe casts: `castAs<T>()`, `requireAs<T>()`, `letAs<T> { }`, `runAs<T> { }`, `applyAs<T> { }` and `alsoAs<T> { }`.

```kotlin
val songs = allSongs.filterByQuery(query = searchText) { song -> song.title }
```

## Removed in 6.0.0

| Removed | Use instead |
|---|---|
| `Random.generateStringWithSize` | `kotlin.random.Random` with a character pool |
| `Locale.displayLanguageName` | `getDisplayLanguage(inLocale)` |
| `Double.toCurrencyString` | `NumberFormat.getCurrencyInstance` |
| `List.replaceItem` | `map` |
| `List.removeItem` | `filterNot` |
| `String.ifEmptyThen`, `String?.ifEmptyOrNullThen` | `ifEmpty { }` |
| `applyWhen`, `alsoWhen` | an `if` expression |
| `Answer.flatMapFailure` | a `when` expression over `Answer` |

## See also

- [Coroutines](../coroutines/README.md): `Answer` helpers for suspend code.
- [Network](../network/README.md): uses `NetworkError`.
