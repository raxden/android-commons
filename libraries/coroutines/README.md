# Coroutines

`commons-coroutines` has helpers for Kotlin coroutines. It has safe launch functions, `Answer` helpers for suspend code and `Flow`, and abstractions for dispatchers, scopes and locks.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-coroutines")

    testImplementation("com.raxdenstudios:commons-coroutines-test")
}
```

The library exposes `commons-core` and `kotlinx-coroutines-android` as `api` dependencies.

## What is inside

| Area | Main names | Page |
|---|---|---|
| Safe launch | `CoroutineScope.safeLaunch`, `CoroutineScope.launch(onError)`, `defaultCoroutineLogger` | [Safe launch](docs/safe-launch.md) |
| Answer and Flow | `coRunCatching`, `coThen`, `coFlatMap`, `Flow.toAnswer` | [Answer and Flow](docs/answer-and-flow.md) |
| Providers and lock | `DispatcherProvider`, `CoroutineScopeProvider`, `SuspendLock` | [Providers and lock](docs/providers-and-lock.md) |

## Quick example

```kotlin
class MyViewModel(private val repository: Repository) : ViewModel() {

    fun load() {
        viewModelScope.safeLaunch {
            val answer = coRunCatching { repository.getData() }
            answer.onCoSuccess { data -> _state.value = State.Success(data) }
        }
    }
}
```

## Removed in 6.0.0

| Removed | Use instead |
|---|---|
| `Answer.coCombine` | `Answer.fold` or a `when` expression |
| `Flow<Answer>.collectResult` | `collect` with `Answer.fold` |

## Tests

Test versions of the providers are in [Coroutines test](../coroutines-test/README.md). To run the tests of this module:

```bash
./gradlew :libraries:coroutines:testDebugUnitTest
```

## See also

- [Core](../core/README.md): the `Answer` type.
- [Coroutines test](../coroutines-test/README.md)
