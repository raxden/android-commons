# Android Compose

`commons-android-compose` has Jetpack Compose helpers: models for text and images, lifecycle observation, `Modifier` and `PaddingValues` extensions, screen orientation lock and a preview annotation.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-android-compose")
}
```

The library exposes the Compose BOM, `runtime`, `ui`, `foundation`, `ui-tooling-preview` and `lifecycle-runtime-compose` as `api` dependencies. It uses `commons-core` internally and does not expose it. It does not expose `material3` or `commons-android`. Add them yourself if you need them.

## StringResource

`StringResource` (in `...compose.model`) describes text without resolving it. You resolve it in a composable with `toText()`.

- `StringResource.ResourceId(resourceId, params)`: a string resource with optional format arguments.
- `StringResource.PlainText(value)`: text from code.
- `StringResource.Empty`: no text.

```kotlin
val title: StringResource = StringResource.ResourceId(R.string.greeting, listOf("Ana"))
Text(text = title.toText())
```

## ImageResource

`ImageResource` (in `...compose.model`) wraps an image source. `toPainter()` is a composable that returns a `Painter`.

- `ImageResource.Drawable(image)`: a `@DrawableRes` id.
- `ImageResource.Vector(image)`: an `ImageVector`.

## ComposableLifecycle

`ComposableLifecycle(observer, lifeCycleOwner)` adds a `LifecycleEventObserver` to the lifecycle owner. It removes the observer when the composable leaves the composition.

```kotlin
ComposableLifecycle(
    observer = LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) onResume()
    },
)
```

## LockScreenOrientation

`LockScreenOrientation(orientation)` locks the activity while the composable is in the composition. It restores the old orientation when it leaves. `ScreenOrientation` has `Unspecified`, `Portrait` and `Landscape`. Without an activity (for example in a preview), nothing changes.

```kotlin
@Composable
fun VideoScreen() {
    LockScreenOrientation(orientation = ScreenOrientation.Landscape)
}
```

## Modifier

In `com.raxdenstudios.commons.android.compose.ext`:

- `Modifier.mirror()`: flips the content horizontally.
- `Modifier.aspectRatio11()`, `aspectRatio43()`, `aspectRatio169()`, `aspectRatio23()`: fixed ratios 1:1, 4:3, 16:9 and 2:3.

## PaddingValues

In the same package:

- `PaddingValues.copy(start, top, end, bottom)`: a composable copy that changes only the sides you give. Outside composition, use the overload with a `LayoutDirection`.
- `PaddingValues + PaddingValues`: adds the two paddings side by side.
- `PaddingValues.coerceBottomAtLeast(other)`: keeps start, top and end. The bottom is the larger of the two, not the sum. Use it when both paddings already include the navigation bar inset.

## PreviewDevices

`PreviewDevices` (in `...compose.preview`) is a multi preview annotation. It shows a composable in light and dark phone previews.

```kotlin
@PreviewDevices
@Composable
private fun GreetingPreview() { Greeting() }
```

## Changes

- 5.0.0: `DevicePreviews` was renamed to `PreviewDevices`. No alias is kept.
- 2.0.0: `runAsync` and `consumeAsync` were removed. Use `rememberCoroutineScope` and `launch`.

## See also

- [Android](../android/README.md)
- [Core](../core/README.md)
