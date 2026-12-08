# System and intents

This page covers info about the device and the app, network checks, and intents for system screens.

Back to the [Android README](../README.md) or the [root README](../../../README.md).

## Context helpers

In `com.raxdenstudios.commons.android.ext`:

| Function | What it does |
|---|---|
| `getPackageInfo()` | The app `PackageInfo`. |
| `firstInstallTimeMillis()` | First install time in epoch milliseconds, or `0`. |
| `releasePackageName(debugSuffix = ".debug")` | The package name without the debug suffix. |
| `areNotificationsEnabled()` | `true` if the app can post notifications now. |
| `isExactAlarmAllowed()` | Always `true` below API 31. |
| `isFullScreenIntentAllowed()` | Always `true` below API 34. |
| `findActivity()` | The `Activity` behind the context, or `null`. |
| `isNetworkConnected()` | Same as `Network.isNetworkConnected`. |
| `registerActivityLifecycleCallbacksOnApplication(callbacks)` | See [Lifecycle and background](lifecycle-and-background.md). |

If `areNotificationsEnabled()` is `false`, ask for `POST_NOTIFICATIONS` (API 33+) with [Permissions](../../permissions/README.md). You can also open `IntentType.NotificationSettings`.

## SDK and Network

`com.raxdenstudios.commons.android.util.SDK`:

- `isEmulator`: `true` on an emulator.
- `getPackageName(context)`, `getVersionName(context)`, `getVersionCode(context)`.
- `hasVirtualNavigationBar(context)`, `getVirtualNavigationBarHeight(context)`, `getStatusBarHeight(context)`.

`Network.isNetworkConnected(context)` is `true` when the active network has internet and Android validated it. Captive portals return `false`. It needs the `ACCESS_NETWORK_STATE` permission.

## IntentFactory

`IntentFactory.build(type)` returns an `Intent`. You start it. The types are in `IntentType`:

- `AppSettings`
- `PlayStore`
- `ShareText(subject, text)`
- `NotificationSettings`
- `ExactAlarmSettings` (API 31+)
- `FullScreenIntentSettings` (API 34+)

```kotlin
val intentFactory: IntentFactory = IntentFactoryImpl(applicationContext)
startActivity(intentFactory.build(IntentType.ShareText(subject = "Check this", text = "Try the app")))
```

## Start activities

In `com.raxdenstudios.commons.android.ext`:

- `Context.intentFor<T>(params)`: an `Intent` for activity `T`. The optional `Parcelable` goes in the `"params"` extra.
- `Intent.startActivity(context, options)`: adds `FLAG_ACTIVITY_NEW_TASK` on a copy if the context is not an activity.
- `Intent.startActivityAndFinishCurrent(context, options)`: starts it and finishes the current activity. It throws if the context has no activity.
- `Intent.startActivityAndFinishAll(context, options)`: starts it in a new task and clears the old one.

## Other helpers

- `StringProvider(context)` has `getString(resId)` and `getString(resId, vararg formatArgs)`. Use it to read strings from a ViewModel.
- `PendingIntentFlags.UPDATE_IMMUTABLE` joins `FLAG_UPDATE_CURRENT` and `FLAG_IMMUTABLE`.

```kotlin
val pendingIntent = PendingIntent.getActivity(
    context, requestCode, intent, PendingIntentFlags.UPDATE_IMMUTABLE,
)
```

## See also

- [Lifecycle and background](lifecycle-and-background.md)
- [Screens and views](screens-and-views.md)
