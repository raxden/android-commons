# Safe launch

This page explains how to launch coroutines so that an uncaught error does not crash the app.

Back to the [Coroutines README](../README.md) or the [root README](../../../README.md).

The functions are in `com.raxdenstudios.commons.coroutines.ext`.

## safeLaunch

`CoroutineScope.safeLaunch(exceptionHandler, block)` launches a coroutine with an exception handler. By default the handler sends the error to `defaultCoroutineLogger`. It returns a `Job`.

```kotlin
viewModelScope.safeLaunch {
    _state.value = State.Success(repository.getData())
}
```

Pass your own `CoroutineExceptionHandler` to replace the default one:

```kotlin
val handler = CoroutineExceptionHandler { _, throwable -> crashlytics.recordException(throwable) }
viewModelScope.safeLaunch(exceptionHandler = handler) { loadData() }
```

## launch with onError

`CoroutineScope.launch(onError, block)` logs the error and then calls `onError`.

```kotlin
viewModelScope.launch(onError = { error -> _state.value = State.Error(error.message) }) {
    _state.value = State.Success(repository.getData())
}
```

## Logger

`CoroutineLogger` has one method: `logError(tag, message, throwable)`. Set `defaultCoroutineLogger` once, for example in `Application.onCreate`. Its default value is `null`, so nothing is logged until you set it. The tag is `"CoroutineException"`.

```kotlin
defaultCoroutineLogger = object : CoroutineLogger {
    override fun logError(tag: String, message: String?, throwable: Throwable) {
        Log.e(tag, message, throwable)
    }
}
```

## ViewModel shortcuts

`commons-android` has `ViewModel.safeLaunch { }` and `ViewModel.launch(onError) { }`. They use `viewModelScope`. See [Lifecycle and background](../../android/docs/lifecycle-and-background.md).

## See also

- [Answer and Flow](answer-and-flow.md)
- [Providers and lock](providers-and-lock.md)
