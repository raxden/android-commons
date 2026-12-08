# Permissions

`commons-permissions` asks for Android runtime permissions. It follows the activity lifecycle and gives you callbacks or a suspend API.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-permissions")
}
```

The library exposes `commons-android` as an `api` dependency.

## Quick start

1. Create one `PermissionsManagerImpl`. Share it with DI if several activities use it.
2. Call `attach(activity)` in `onCreate` of each activity that asks for permissions.
3. Call `requestPermission`.

```kotlin
class MainActivity : ComponentActivity() {

    private val permissionsManager: PermissionsManager = PermissionsManagerImpl()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionsManager.attach(this)
    }

    private fun openCamera() {
        permissionsManager.requestPermission(
            PermissionsManager.Callbacks(
                onGranted = { startCamera() },
                onRationale = { showRationaleDialog() },
                onDenied = { showDeniedMessage() },
            ),
            Permission.Camera,
        )
    }
}
```

`attach` must run before the activity is `STARTED`. A request made before that calls `onDenied`.

## Suspend API

In `com.raxdenstudios.commons.permissions.ext`:

```kotlin
when (val result = permissionsManager.requestPermission(Permission.RecordAudio)) {
    is PermissionResult.Granted -> startRecording()
    is PermissionResult.Rationale -> showRationaleDialog(result.permission)
    is PermissionResult.Denied -> showDeniedMessage()
}
```

`Rationale` means the system dialog was not shown. Explain the permission to the user. Then call `requestPermissionAfterRationale(permission)` to show the dialog.

## Main API

| Name | What it does |
|---|---|
| `attach(activity)` | Adds an activity to the manager. |
| `requestPermission(callbacks, vararg permissions)` | Asks for one or more permissions. |
| `requestPermissionAfterRationale(callbacks, vararg permissions)` | Shows the dialog even if a rationale applies. |
| `hasPermission(onGranted, permission)` | Checks a permission without asking. |
| `shouldShowRationale(permission)` | `true` if you should explain before asking again. |
| `PermissionsManager.Callbacks(onGranted, onRationale, onDenied)` | Callbacks. Each receives the `Permission`. |

## Permission

`Permission` is a sealed class. Each case has a `value` with the Android permission name.

`Camera`, `AccessFineLocation`, `AccessCoarseLocation`, `ReadContacts`, `WriteContacts`, `RecordAudio`, `CallPhone`, `ReadExternalStorage`, `WriteExternalStorage`, `PostNotifications` (API 33+), and `Other(permission)` for any other name.

`Permission.fromValue(value)` maps a raw name to a `Permission`.

`RationaleDialog` has the string resources for a rationale dialog. It has two cases: `Camera` and `AccessFineLocation`.

## More detail

- [Several activities and background use](docs/activities-and-background.md)
- [Notifications and results](docs/notifications-and-results.md)

## Tests

```bash
./gradlew :libraries:permissions:testDebugUnitTest
```

## See also

- [Android](../android/README.md)
