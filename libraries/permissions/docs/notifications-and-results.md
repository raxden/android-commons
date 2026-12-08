# Notifications and results

This page covers the notification permission, the rationale flow, and what each result means.

Back to the [Permissions README](../README.md) or the [root README](../../../README.md).

## Notification permission

`POST_NOTIFICATIONS` is a runtime permission only on API 33 and above. Below API 33, do not request it. Check `Context.areNotificationsEnabled()` (from [Android](../../android/docs/system-and-intents.md)). If it is `false`, open `IntentType.NotificationSettings`.

```kotlin
val canPost = when {
    context.areNotificationsEnabled() -> true
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> false
    else -> {
        permissionsManager.requestPermissionAfterRationale(Permission.PostNotifications)
        context.areNotificationsEnabled()
    }
}
```

`Granted` only says the permission is granted. The user can still turn off notifications for the app or a channel. So `areNotificationsEnabled()` is the final answer.

## Rationale flow

1. Call `requestPermission`. If a rationale applies, you get `onRationale` (or `PermissionResult.Rationale`). No dialog is shown.
2. Show your own explanation.
3. Call `requestPermissionAfterRationale`. It shows the system dialog.

Calling `requestPermission` again would only return `Rationale` again.

`shouldShowRationale(permission)` is `false` for a permission that was never requested. It is also `false` after "do not ask again". So it cannot tell a first request from a permanent denial.

## Results

| Result | When |
|---|---|
| `Granted` | The permission is granted. No dialog is shown if it was already granted. |
| `Rationale` | The system says you should explain first. |
| `Denied` | The user said no, or the request could not show a dialog. |

`Denied` does not tell you why. It covers no attached activity, an activity not created yet, a user "no", and a permanent block. Use `shouldShowRationale` before you ask. Open the app settings when the dialog no longer shows.

Starting a new request that shows the dialog ends an older waiting request with `Denied`. Cancelling the calling coroutine stops the wait.

## Custom implementations

`shouldShowRationale` is a member of the `PermissionsManager` interface. If you write your own implementation, you must add it. `requestPermissionAfterRationale` has a default body that calls `requestPermission`.

## See also

- [Activities and background use](activities-and-background.md)
- [Permissions README](../README.md)
