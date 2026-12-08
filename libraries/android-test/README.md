# Android Test

`commons-android-test` has helpers for instrumented tests: a base test runner and an OkHttp idling resource.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    androidTestImplementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    androidTestImplementation("com.raxdenstudios:commons-android-test")
}
```

## AppTestRunner

`AppTestRunner` extends `AndroidJUnitRunner`. Subclass it to use a different `Application` in tests. Then set your class as `testInstrumentationRunner`.

```kotlin
class TestRunner : AppTestRunner() {
    override fun newApplication(cl: ClassLoader?, className: String?, context: Context?): Application =
        super.newApplication(cl, TestApplication::class.java.name, context)
}
```

## OkHttp3IdlingResource

Espresso waits for OkHttp calls to end before it checks the UI.

```kotlin
val idlingResource = OkHttp3IdlingResource.create("api", okHttpClient)
Espresso.registerIdlingResources(idlingResource)
```

`create` replaces the idle callback of the client dispatcher. Use one resource for each client.

## Removed in 6.0.0

| Removed | What to do |
|---|---|
| `TestPage` | Keep your own page object base class. |
| `RESTMockServerRule` | Start `RESTMockServer` in your own rule. |
| `ViewMatchers`, `TextInputLayoutMatchers`, `RecyclerViewMatchers`, `SwipeRefreshLayoutMatchers`, `ProgressBarMatchers`, `TabLayoutMatchers` | Keep your own copies. |
| Transitive `swiperefreshlayout`, RESTMock and MockWebServer dependencies | Declare them in your own test modules. |

## See also

- [Coroutines test](../coroutines-test/README.md)
- [Network](../network/README.md)
