# Screens and views

This page covers extensions for activities, fragments, views and `SavedStateHandle`. All are in `com.raxdenstudios.commons.android.ext`.

Back to the [Android README](../README.md) or the [root README](../../../README.md).

## Activity

- `setFullScreen()`: hides the navigation bar and enters full screen.
- `loadParcelable<T>(key, defaultValue) { value -> }`: reads a `Parcelable` from the intent. It calls the block only if a value exists.
- `setResultOK()` and `setResultOKAndFinish()`.

## Fragments

`FragmentActivity` and `Fragment` have the same helpers. A `Fragment` uses its child fragment manager.

| Function | What it does |
|---|---|
| `loadFragment<T>(containerView, savedInstanceState) { create }` | Reuses the fragment after a restore. Otherwise it creates and adds one. |
| `loadDialogFragment<T>(tag, isCancelable) { create }` | Finds or adds a dialog fragment with `commitNow`. |
| `closeFragment(fragment)` | On `FragmentActivity`. Removes the fragment. |
| `Fragment.close()` | Removes this fragment. |
| `Fragment.inflateView(layoutId, root)` | Inflates a layout. |

Do not call `loadDialogFragment` while the fragment manager runs transactions. `commitNow` throws an `IllegalStateException` then.

## View

| Function | What it does |
|---|---|
| `setPaddingTop(padding)` | Changes only the top padding. |
| `visibleGone(visible)` | `VISIBLE` or `GONE`. |
| `isVisible()`, `isGone()`, `isInvisible()` | Check the visibility. |
| `doItSelectable()`, `doItUnselectable()` | Set `isSelected`. |
| `doItClickable()`, `doItNonClickable()` | Set `isClickable`. |
| `getColor(resId)`, `getDrawable(resId)` | Read a resource with `ContextCompat`. |
| `startFadeInAnimation()`, `startFadeOutAnimation()` | Run the system fade animations. |
| `setSafeOnClickListener(debounceTime = 500) { }` | Ignores fast repeated clicks. |
| `useStyledAttributes(attrs, styleableResId, ...) { }` | Reads styled attributes and recycles them. |

`ViewGroup` has `inflateView(layoutRes, attachToRoot)` and `inflateViewIfEditMode(layoutRes, attachToRoot)`.

## SavedStateHandle

All read a typed value. The type check does not see generic arguments.

| Function | Missing or wrong type |
|---|---|
| `getOrNull<T>(key)` | Returns `null`. |
| `getOrDefault(key, value)` | Returns `value`. |
| `getOrThrow<T>(key)` | Throws `IllegalStateException`. |
| `getOrThrow<T>(key, message)` | Throws with your message if the key is missing. |
| `getOrElse<R, T>(key) { error -> }` | Returns the result of the block. |

```kotlin
val id: Long = savedStateHandle.getOrThrow("id")
val query: String = savedStateHandle.getOrDefault("query", "")
```

## Application

`Application.initCompatVector()` enables compat vector drawables.

## See also

- [System and intents](system-and-intents.md)
- [Lifecycle and background](lifecycle-and-background.md)
