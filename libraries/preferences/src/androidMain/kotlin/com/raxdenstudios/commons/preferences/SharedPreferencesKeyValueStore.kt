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

    /** `commit` on purpose: `apply` would hide a write that failed. */
    override fun edit(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        val editor = sharedPreferences.edit()
        SharedPreferencesEditor(editor).block()
        return editor.commit()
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

private class SharedPreferencesEditor(
    private val editor: SharedPreferences.Editor,
) : KeyValueStore.Editor {

    override fun putString(
        key: String,
        value: String?,
    ) {
        editor.putString(key, value)
    }

    override fun putStringSet(
        key: String,
        values: Set<String>?,
    ) {
        editor.putStringSet(key, values?.toSet())
    }

    override fun putInt(
        key: String,
        value: Int,
    ) {
        editor.putInt(key, value)
    }

    override fun putLong(
        key: String,
        value: Long,
    ) {
        editor.putLong(key, value)
    }

    override fun putBoolean(
        key: String,
        value: Boolean,
    ) {
        editor.putBoolean(key, value)
    }

    override fun remove(
        key: String,
    ) {
        editor.remove(key)
    }
}
