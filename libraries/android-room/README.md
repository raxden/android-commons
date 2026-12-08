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

The library exposes `room-runtime` and `room-ktx` as `api` dependencies. You must add the Room compiler yourself. The library has no type converters.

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

## See also

- [Android](../android/README.md)
