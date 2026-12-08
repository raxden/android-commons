# Lifecycle and background

This page covers activity callbacks, broadcast receivers, clocks, WorkManager and ViewModel helpers.

Back to the [Android README](../README.md) or the [root README](../../../README.md).

## Activity lifecycle callbacks

- `ActivityLifecycleCallbacksAdapter` (in `com.raxdenstudios.commons.android.util`) is an open class. Every callback does nothing. Override only the ones you need.
- `Context.registerActivityLifecycleCallbacksOnApplication(callbacks)` registers the callbacks on the `Application`. Use it in code that only has a `Context`. It throws `IllegalStateException` if the application context is not an `Application`.
- `Application.doOnActivityCreated<A> { activity -> }` runs for each new activity of type `A`. It returns the callbacks, so you can unregister them.

```kotlin
class EdgeToEdgeInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        (context.applicationContext as? Application)
            ?.doOnActivityCreated<ComponentActivity> { activity -> activity.enableEdgeToEdge() }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
```

## ActivityHolder

`ActivityHolder` keeps a weak reference to a `ComponentActivity`. Call `attach(activity)` and `detach(activity)`. `resumedActivity()` returns the activity only while it is resumed, or `null`.

`ComponentActivity` also has `isAtLeastCreated()`, `isAtLeastStarted()` and `isAtLeastResumed()`.

## BroadcastReceiver.goAsync

`BroadcastReceiver.goAsync(scope, timeout, onTimeout) { }` runs suspend work from `onReceive`. It always calls `PendingResult.finish()`. This also happens if the block throws, is cancelled or times out.

An exception from the block reaches the exception handling of `scope`. Catch it inside the block if it must not fail the scope. Keep the work well under 10 seconds.

```kotlin
override fun onReceive(context: Context, intent: Intent) {
    goAsync(scope = scope, timeout = 8.seconds, onTimeout = { Timber.w("Sync timed out") }) {
        syncTopic()
    }
}
```

## MonotonicClock

`MonotonicClock` reads `SystemClock.elapsedRealtime()`. It does not jump when the user changes the wall clock. Use it for timers and play time. `MonotonicClock.System` is the real clock. In tests, pass a lambda.

```kotlin
class PlayTimer(private val clock: MonotonicClock = MonotonicClock.System) {
    private val startedAt = clock.elapsedRealtimeMillis()
    fun elapsedMillis(): Long = clock.elapsedRealtimeMillis() - startedAt
}

val timer = PlayTimer(clock = MonotonicClock { testScheduler.currentTime })
```

For the current date, inject `java.time.Clock`. Tests can use `MutableClock` from [Coroutines test](../../coroutines-test/README.md).

## ViewModel

- `ViewModel.safeLaunch { }` launches on `viewModelScope`. It logs uncaught errors.
- `ViewModel.launch(onError) { }` does the same and also calls `onError`.

## WorkManager

`WorkManager.enqueueUniqueOneTime<W>(policy, uniqueName, configure)` enqueues unique one-time work. The default policy is `ExistingWorkPolicy.KEEP`. The default name is the worker class name.

```kotlin
WorkManager.getInstance(context).enqueueUniqueOneTime<SyncWorker>(
    policy = ExistingWorkPolicy.REPLACE,
) {
    setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
}
```

## See also

- [System and intents](system-and-intents.md)
- [Coroutines](../../coroutines/README.md)
