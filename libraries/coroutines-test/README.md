# Coroutines Test

`commons-coroutines-test` has helpers to test coroutine code. It has a main dispatcher rule, test versions of the `commons-coroutines` providers and two controllable `java.time.Clock` classes.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    testImplementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    testImplementation("com.raxdenstudios:commons-coroutines-test")
}
```

The library exposes `commons-coroutines`, JUnit 4, `kotlinx-coroutines-test` and Turbine as `api` dependencies.

## MainDispatcherRule

A JUnit rule that sets `Dispatchers.Main` to a test dispatcher. The default is `UnconfinedTestDispatcher`.

```kotlin
@get:Rule
val mainDispatcherRule = MainDispatcherRule()
```

## TestDispatcherProvider

A `DispatcherProvider` that returns one dispatcher for `main`, `io` and `default`. The default is `UnconfinedTestDispatcher`. Pass a `StandardTestDispatcher` to share the scheduler with `runTest`.

```kotlin
@Test
fun test() = runTest {
    val dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
    val viewModel = MyViewModel(dispatchers = dispatchers)
}
```

## TestCoroutineScopeProvider

A `CoroutineScopeProvider` that returns one scope for `main`, `io` and `default`. Use it with `backgroundScope`. The test cancels that scope when it ends.

```kotlin
@Test
fun test() = runTest {
    val monitor = AppSessionMonitor(scopes = TestCoroutineScopeProvider(backgroundScope))
}
```

## MutableClock

A `java.time.Clock` that you move by hand. It is in `com.raxdenstudios.commons.coroutines.test.time`. Clocks made with `withZone` share the same instant.

```kotlin
val clock = MutableClock(initial = Instant.parse("2026-01-01T00:00:00Z"))

clock.advanceBy(5.minutes)               // kotlin.time.Duration
clock.advanceBy(Duration.ofSeconds(30))  // java.time.Duration
clock.set(Instant.parse("2026-01-02T00:00:00Z"))
```

## virtualClock

`TestScope.virtualClock(origin, zone)` returns a `Clock` that follows the virtual time of `runTest`. Its instant is `origin` plus `testScheduler.currentTime`.

```kotlin
@Test
fun test() = runTest {
    val clock = virtualClock(origin = Instant.parse("2026-01-01T22:00:00Z"))

    advanceTimeBy(1.hours)
    // clock.instant() is 2026-01-01T23:00:00Z
}
```

## See also

- [Coroutines](../coroutines/README.md)
- [Android](../android/docs/lifecycle-and-background.md): `MonotonicClock`.
