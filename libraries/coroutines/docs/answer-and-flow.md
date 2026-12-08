# Answer and Flow

This page covers the `Answer` helpers for suspend code, and the `Flow` helpers. `Answer` is in [Core](../../core/README.md).

Back to the [Coroutines README](../README.md) or the [root README](../../../README.md).

The functions are in `com.raxdenstudios.commons.coroutines.ext`.

## Suspend functions

They are like the functions in `commons-core`, but the lambda can suspend.

| Function | What it does |
|---|---|
| `T.coRunCatching { }` | Returns `Success`, or `Failure` with the `Throwable`. It rethrows `CancellationException`. |
| `coThen { }` | Maps the success value. |
| `coThenFailure { }` | Maps the failure value. |
| `coFlatMap { }` | Maps the success value to another `Answer`. |
| `coFlatMapFailure { }` | Maps the failure value to another `Answer`. |
| `onCoSuccess { }` | Runs a suspend side effect on success. |
| `onCoFailure { }` | Runs a suspend side effect on failure. |

```kotlin
val result: Answer<User, Throwable> = coRunCatching { api.getUser(userId) }

val profile: Answer<Profile, Throwable> = result.coFlatMap { user ->
    coRunCatching { api.getProfile(user.id) }
}

profile
    .onCoSuccess { analytics.trackProfileLoaded() }
    .onCoFailure { error -> analytics.trackError(error) }
```

## Flow

| Function | What it does |
|---|---|
| `Flow<Answer<T, E>>.then { }` | Maps each success value. |
| `Flow<Answer<T, E>>.thenFailure { }` | Maps each failure value. |
| `Flow<T>.toAnswer()` | Wraps each item in `Success`. An error in the upstream becomes one `Failure` with the `Throwable`. |
| `Flow<T>.toAnswer(mapFailure)` | The same, with your own error type. |

```kotlin
repository.observeItems()
    .toAnswer()
    .then { items -> items.sortedBy { it.name } }
    .collect { answer ->
        when (answer) {
            is Answer.Success -> showItems(answer.value)
            is Answer.Failure -> showError(answer.value)
        }
    }
```

## See also

- [Safe launch](safe-launch.md)
- [Providers and lock](providers-and-lock.md)
