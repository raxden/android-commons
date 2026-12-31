# Android Room

`commons-android-room` has `BaseDao`, a generic interface for Room DAOs.

Back to the [root README](../../README.md).

## Add it

```kotlin
dependencies {
    implementation(platform("com.raxdenstudios:commons-bom:<latest-version>"))
    implementation("com.raxdenstudios:commons-android-room")
    ksp("androidx.room:room-compiler:<room-version>")
}
```

See the root README for the repository setup. In a Kotlin Multiplatform module, add the same dependency to `commonMain`, and the compiler to the KSP configuration of each target, for example `kspAndroid` and `kspIosArm64`.

The library exposes `room-runtime` as an `api` dependency. On Android it also exposes `room-ktx`. You must add the Room compiler yourself. The library has no type converters.

## Platforms

This is a Kotlin Multiplatform library. It has three targets: Android, `iosArm64` (devices) and `iosSimulatorArm64` (simulators on Apple Silicon). There is no target for simulators on Intel Macs.

All the code is common, so `BaseDao` works on Android and iOS. The artifact keeps the name `commons-android-room`, so apps do not have to change it.

## BaseDao

`BaseDao<T>` is in `com.raxdenstudios.commons.android.room`. Extend it in your own DAO. All methods are `suspend`.

| Method | What it does |
|---|---|
| `insert(type)` / `insert(types)` | Inserts. On conflict it replaces. Returns the row id or ids. |
| `insertIgnore(type)` / `insertIgnore(types)` | Inserts. On conflict it keeps the old row. Returns the row id or ids. |
| `update(type)` / `update(type: List)` | Updates. Returns the number of rows changed. |
| `delete(type)` / `delete(type: List)` | Deletes. Returns the number of rows removed. |
| `upsert(type)` / `upsert(types)` | Inserts or updates. Returns nothing. |

`upsert` updates an existing row in place. Rows with `ON DELETE CASCADE` children keep them.

```kotlin
@Dao
interface UserDao : BaseDao<UserEntity> {
    @Query("SELECT * FROM users")
    suspend fun getAll(): List<UserEntity>
}
```

## Tests

To run the tests of this module:

```bash
./gradlew :libraries:android-room:testDebugUnitTest
```

They run on the JVM with Robolectric, against a Room database declared in the test.

## See also

- [Android](../android/README.md)
