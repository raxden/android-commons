# Providers and lock

This page covers interfaces for dispatchers, scopes and locks. You inject them, so tests can replace them.

Back to the [Coroutines README](../README.md) or the [root README](../../../README.md).

They are in `com.raxdenstudios.commons.coroutines`.

## DispatcherProvider

`DispatcherProvider` has three properties: `main`, `io` and `default`. `DefaultDispatcherProvider` maps them to `Dispatchers.Main`, `Dispatchers.IO` and `Dispatchers.Default`.

```kotlin
class MyViewModel(private val dispatchers: DispatcherProvider) : ViewModel() {

    fun load() {
        viewModelScope.launch(dispatchers.io) {
            val data = repository.getData()
            withContext(dispatchers.main) { _state.value = State.Success(data) }
        }
    }
}
```

## CoroutineScopeProvider

`CoroutineScopeProvider` has three scopes: `main`, `io` and `default`. `DefaultCoroutineScopeProvider(dispatcherProvider)` creates each scope once, with its own `SupervisorJob`.

```kotlin
val scopes: CoroutineScopeProvider = DefaultCoroutineScopeProvider()
scopes.io.launch { syncData() }
```

## SuspendLock

`SuspendLock` has one method: `withLock(block)`. `MutexSuspendLock` uses a `Mutex`. The lock is released when the block ends, throws or is cancelled.

- Use one instance for all code that must not overlap. A DI singleton works well.
- The lock is not reentrant. Calling `withLock` inside the block waits forever.
- All locks share one type. If an app has several, give each one a DI qualifier.

```kotlin
class SyncTopicUseCase(private val lock: SuspendLock) {
    suspend operator fun invoke(): Topic = lock.withLock { readAndSave() }
}

val topicLock: SuspendLock = MutexSuspendLock()
```

## See also

- [Coroutines test](../../coroutines-test/README.md): `TestDispatcherProvider` and `TestCoroutineScopeProvider`.
- [Safe launch](safe-launch.md)
