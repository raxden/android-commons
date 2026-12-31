package com.raxdenstudios.commons.preferences

import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * This `SharedPreferences` file as a [KeyValueStore]. Keys and types on disk stay the same, so files written before
 * keep working, and other code can still use the same `SharedPreferences`.
 *
 * Use it with a file from `Context.getSharedPreferences`. Each [KeyValueStore.edit] reads all the values of the file,
 * so it is not a good fit for a `SharedPreferences` that decrypts them.
 *
 * ```kotlin
 * val store = context.getSharedPreferences("onboarding", Context.MODE_PRIVATE).asKeyValueStore()
 * ```
 */
fun SharedPreferences.asKeyValueStore(): KeyValueStore = SharedPreferencesKeyValueStore(this)

internal class SharedPreferencesKeyValueStore(
    private val sharedPreferences: SharedPreferences,
) : KeyValueStore {

    override fun contains(
        key: String,
    ): Boolean = sharedPreferences.contains(key)

    override fun getString(
        key: String,
    ): String? = sharedPreferences.getString(key, null)

    /** A copy on purpose: the set that `SharedPreferences` returns is its own instance and must not be modified. */
    override fun getStringSet(
        key: String,
    ): Set<String>? = sharedPreferences.getStringSet(key, null)?.toSet()

    override fun getInt(
        key: String,
        default: Int,
    ): Int = sharedPreferences.getInt(key, default)

    override fun getLong(
        key: String,
        default: Long,
    ): Long = sharedPreferences.getLong(key, default)

    override fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean = sharedPreferences.getBoolean(key, default)

    /**
     * `commit` on purpose: `apply` would hide a write that failed. A `commit` that fails still changes the values in
     * memory, so the old ones are put back.
     *
     * The lock is the `SharedPreferences` itself: `Context.getSharedPreferences` gives the same instance for the
     * same file, so two stores over one file cannot write between the copy of the old values and their return.
     */
    override fun edit(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        val changes = collectChanges(block)
        return synchronized(sharedPreferences) {
            val storedValues = sharedPreferences.all
            val oldValues = changes.keys.associateWith { key -> storedValues[key] }
            val isWritten = commit(changes)
            // The result is not used: this can fail on disk too, but the values in memory are already the old ones.
            if (!isWritten) commit(oldValues)
            isWritten
        }
    }

    /** Writes [values] together. A null value removes its key. */
    private fun commit(
        values: Map<String, Any?>,
    ): Boolean {
        val editor = sharedPreferences.edit()
        values.forEach { (key, value) -> editor.put(key, value) }
        return editor.commit()
    }

    /** `Float` is here only to put back a value written by other code: [KeyValueStore.Editor] cannot write it. */
    private fun SharedPreferences.Editor.put(
        key: String,
        value: Any?,
    ) {
        when (value) {
            null -> remove(key)
            is String -> putString(key, value)
            is Set<*> -> putStringSet(key, value.filterIsInstance<String>().toSet())
            is Int -> putInt(key, value)
            is Long -> putLong(key, value)
            is Boolean -> putBoolean(key, value)
            is Float -> putFloat(key, value)
            else -> error("Type not supported for the key $key")
        }
    }

    /**
     * `SharedPreferences` keeps only a weak reference to its listeners. The block of `awaitClose` uses the listener, so
     * it stays alive while the flow is collected. The key is null when the whole file was cleared (API 30).
     */
    override fun observe(
        key: String,
        emitsOnStart: Boolean,
    ): Flow<Unit> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
            if (changedKey == null || changedKey == key) trySend(Unit)
        }
        sharedPreferences.registerOnSharedPreferenceChangeListener(listener)
        if (emitsOnStart) trySend(Unit)
        awaitClose { sharedPreferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }.conflate()
}
