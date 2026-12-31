package com.raxdenstudios.commons.preferences

import kotlinx.coroutines.flow.Flow

/**
 * A small store of values by key, for common code that cannot use `SharedPreferences`.
 *
 * On Android it is a thin layer over a `SharedPreferences` file (`asKeyValueStore()`), with the same keys and types on
 * disk. On iOS it uses the standard `NSUserDefaults` of the app (`userDefaultsKeyValueStore(name)`).
 * [InMemoryKeyValueStore] is for tests and previews.
 *
 * The first read can wait until the file is loaded, and [edit] writes to disk before it returns. Call [edit] on an IO
 * dispatcher.
 *
 * ## Values of another type
 *
 * Read a key with the type it was written with. On Android and in [InMemoryKeyValueStore], reading a value of another
 * type throws a [ClassCastException]. On iOS it does not throw: numbers and booleans are converted to each other, and
 * to text when they are read as one. Any other value of another type reads as a missing one: null or the default.
 *
 * ## Usage
 *
 * ```kotlin
 * val isWritten = store.edit {
 *     putString("state", "Owned")
 *     putLong("updated_at", now)
 *     remove("token")
 * }
 * check(isWritten) { "The entitlement could not be written" }
 *
 * val state: String? = store.getString("state")
 * ```
 */
interface KeyValueStore {

    /** Whether there is a value under [key], of any type. */
    operator fun contains(
        key: String,
    ): Boolean

    /** The text under [key], or null when there is none. */
    fun getString(
        key: String,
    ): String?

    /** A copy of the set under [key], or null when there is none. The copy does not change with later writes. */
    fun getStringSet(
        key: String,
    ): Set<String>?

    /** The number under [key], or [default] when there is none. */
    fun getInt(
        key: String,
        default: Int,
    ): Int

    /** The number under [key], or [default] when there is none. */
    fun getLong(
        key: String,
        default: Long,
    ): Long

    /** The boolean under [key], or [default] when there is none. */
    fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean

    /**
     * Runs [block] and then writes all its changes together, or none. Returns false when they could not be written:
     * the store then keeps the old values.
     *
     * It blocks the thread until the write ends, so call it on an IO dispatcher. When [block] throws, nothing is
     * written and the exception reaches the caller. The [Editor] is only valid inside [block]. Reads inside [block]
     * do not see its changes yet.
     *
     * Limits of each platform:
     * - Android: this is `commit()`. Until it returns, readers and collectors of [observe] can already see the new
     *   values. When it fails, the old values are put back before it returns, and [observe] can emit again. Edits from
     *   any store over the same `SharedPreferences` instance wait for each other, but a value written to the same key
     *   during a write that fails, directly in `SharedPreferences` or from one of its listeners, can be lost.
     * - iOS: `NSUserDefaults` saves to disk later and reports no errors, so the result is always true. The keys are
     *   set one by one: another thread, or a process that dies in the middle, can see only some of them.
     */
    fun edit(
        block: Editor.() -> Unit,
    ): Boolean

    /**
     * Emits every time the value of [key] changes, from any store over the same data in this process. It tells that
     * there is a change, not the new value: read the store to get it.
     *
     * There is no initial value by default. To read the current value and then follow it, set [emitsOnStart]: the flow
     * also emits once when it is already listening, so no change is lost between the first read and the next ones.
     * (With `onStart { emit(Unit) }` the first read happens before the flow listens.)
     *
     * Changes that arrive while the collector is busy are joined in one emission. The store listens only while the flow
     * is collected.
     *
     * [Editor] cannot clear a store, but other Android code can call `SharedPreferences.Editor.clear()`. On API 28 and
     * 29 Android tells nobody about it, so the flow does not emit. From API 30, in apps that target API 30 or higher,
     * the flow always emits, even if [key] had no value.
     *
     * ```kotlin
     * store.observe("completed", emitsOnStart = true)
     *     .map { store.getBoolean("completed", false) }
     *     .distinctUntilChanged()
     *     .flowOn(dispatcherProvider.io)
     * ```
     */
    fun observe(
        key: String,
        emitsOnStart: Boolean = false,
    ): Flow<Unit>

    /** The changes of one [edit]. When a key is changed more than once, the last change wins. */
    interface Editor {

        /** Puts [value] under [key], or removes the key when [value] is null. */
        fun putString(
            key: String,
            value: String?,
        )

        /** Puts a copy of [values] under [key], or removes the key when [values] is null. */
        fun putStringSet(
            key: String,
            values: Set<String>?,
        )

        /** Puts [value] under [key]. */
        fun putInt(
            key: String,
            value: Int,
        )

        /** Puts [value] under [key]. */
        fun putLong(
            key: String,
            value: Long,
        )

        /** Puts [value] under [key]. */
        fun putBoolean(
            key: String,
            value: Boolean,
        )

        /** Removes [key] and its value. Does nothing when there is none. */
        fun remove(
            key: String,
        )
    }
}
