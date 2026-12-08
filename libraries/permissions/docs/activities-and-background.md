# Activities and background use

This page explains how the manager works with several activities, and how to check permissions without an activity.

Back to the [Permissions README](../README.md) or the [root README](../../../README.md).

## Several activities

Attach every activity that can ask for permissions. Do it in each `onCreate`. The manager keeps the activities in a stack. Each activity registers its own result launcher when it is created.

Requests, `shouldShowRationale` and `hasPermission` use the most recent attached activity that is still alive. If that activity is destroyed, the manager uses the one below it. Share one manager (a DI singleton) for this.

```kotlin
class AlarmActivity : ComponentActivity() {
    private val permissionsManager: PermissionsManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionsManager.attach(this)
    }
}
```

## What happens to a waiting request

- A request that waits for the dialog belongs to the activity that showed it.
- If that activity is destroyed for good, the request is denied.
- If it is recreated (for example after a rotation), the request is kept and the new instance gets the result.
- Destroying another activity does not change the request.
- If the activity on top is attached but not created yet, requests call `onDenied`. The manager does not use an activity below it.

The manager keeps an id in the saved state of the activity. It uses the id to give the old place back to the recreated activity. If another attached activity is created first (a deep link, for example), the old place is dropped and its request is denied. The new activity goes on top of the stack.

Keep callbacks free of references to the activity. Use a ViewModel. Otherwise the old activity stays in memory until the result arrives.

## Background use

Pass a `Context` to `PermissionsManagerImpl` to check permissions with no activity. This works from a service, a worker or an FCM message. Use the application context.

```kotlin
val permissionsManager: PermissionsManager = PermissionsManagerImpl(applicationContext)
```

With Koin:

```kotlin
val permissionsModule = module {
    single { PermissionsManagerImpl(androidContext()) } bind PermissionsManager::class
}
```

| Call | Without an attached activity |
|---|---|
| `hasPermission` | Uses the application context. Returns `false` if there is none. |
| `requestPermission` | Calls `onDenied` (or returns `PermissionResult.Denied`). |
| `shouldShowRationale` | Returns `false`. It has no context fallback. |

`hasPermission` calls `onGranted` right away, on the calling thread.

## See also

- [Notifications and results](notifications-and-results.md)
- [Permissions README](../README.md)
