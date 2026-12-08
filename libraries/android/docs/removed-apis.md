# Removed APIs

These APIs were removed from `commons-android` in 6.0.0. The table shows what to use now.

Back to the [Android README](../README.md) or the [root README](../../../README.md).

| Removed | Use instead |
|---|---|
| `Event`, `LiveData` extensions `observeEvent`, `observe`, `update` | `StateFlow`, `SharedFlow`, `collectAsStateWithLifecycle` |
| `launchAndCollect` | `repeatOnLifecycle(Lifecycle.State.STARTED)` |
| `ListDiffAdapter`, `FragmentBottomNavigationDelegate`, `FragmentViewPager2Delegate`, `FragmentDialog2`, `ActivityProvider` | Your own copy, or Compose |
| Property delegates for arguments, content view and fragments, and `SharedPreferencesDelegate` | Read the extras or arguments directly, or use `SavedStateHandle` |
| `ViewPagerExtension`, `ViewPager2Extension` | The ViewPager2 APIs |
| `AppBarLayoutExtension`, `TextViewExtension`, `RecyclerViewExtension`, `NestedScrollViewExtension`, `SwipeRefreshLayoutExtension`, `StringExtension`, `BitmapExtension`, `DrawableExtensions`, `DialogExtension`, `MaterialAlertDialogExtensions`, `NavigationBarExtensions` | The framework or Material APIs |
| `Int.toDp()`, `Int.toPx()` | Compose `Dp`, or `TypedValue.applyDimension` |
| `KeyboardExtension` | `WindowInsetsControllerCompat.show(ime())` and `hide(ime())` |
| `View.doItVisible()`, `doItGone()`, `doItInvisible()` | `isVisible`, `isGone`, `isInvisible` from `androidx.core.view` |
| `View.onFocusGained`, `onFocusLost` | `View.setOnFocusChangeListener` |
| `View.closeKeyboardWhenTouchScreen`, `View.clicks()` | Your own code |
| `Activity.setStatusBarSafeArea`, `setVirtualNavigationBarSafeArea` | `WindowInsets` |
| `Activity.setResultOKWithData`, `setResultOKWithDataAndFinish` | `setResult` with an explicit `Intent` |
| `Context.createTemporalImageFile()` | `File.createTempFile` |
| `DialogFragment.showForResult` | The Fragment Result API |
| `AppCompatActivity.setupToolbar`, `DialogFragment.setFullscreen` | Your own code |
| `material` and `swiperefreshlayout` dependencies | Declare them in your own module |

## See also

- [Android README](../README.md)
