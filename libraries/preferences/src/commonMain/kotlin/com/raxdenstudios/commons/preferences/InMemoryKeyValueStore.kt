package com.raxdenstudios.commons.preferences

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * A [KeyValueStore] that keeps the values in memory, for tests and previews. It starts empty, saves nothing to disk and
 * can be used from several threads.
 *
 * [observe] compares values. If a value changes and goes back to the old one while the collector is busy, it emits
 * nothing. On Android it emits once.
 *
 * Use [failNextEdit] to test a write that fails:
 *
 * ```kotlin
 * val store = InMemoryKeyValueStore()
 * store.failNextEdit()
 *
 * val result = dataSource.setStatus(OnboardingStatus.Completed)
 *
 * assertTrue(result.isFailure)
 * ```
 */
class InMemoryKeyValueStore : KeyValueStore {

    private val values = MutableStateFlow<Map<String, Any>>(emptyMap())
    private val isNextEditFailing = MutableStateFlow(false)

    /**
     * Makes the next [edit] return false and change nothing. Later edits work again. An [edit] whose block throws does
     * not count.
     *
     * This does not copy what Android does after a failed write: there the store already shows the new values, and the
     * next write that works saves them. See [KeyValueStore.edit].
     */
    fun failNextEdit() {
        isNextEditFailing.value = true
    }

    override fun contains(
        key: String,
    ): Boolean = key in values.value

    override fun getString(
        key: String,
    ): String? = values.value[key] as String?

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(
        key: String,
    ): Set<String>? = (values.value[key] as Set<String>?)?.toSet()

    override fun getInt(
        key: String,
        default: Int,
    ): Int = values.value[key] as Int? ?: default

    override fun getLong(
        key: String,
        default: Long,
    ): Long = values.value[key] as Long? ?: default

    override fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean = values.value[key] as Boolean? ?: default

    override fun edit(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        val changes = collectChanges(block)
        if (isNextEditFailing.getAndUpdate { false }) return false
        values.update { current -> current.with(changes) }
        return true
    }

    override fun observe(
        key: String,
        emitsOnStart: Boolean,
    ): Flow<Unit> = values
        .map { current -> current[key] }
        .distinctUntilChanged()
        .drop(if (emitsOnStart) 0 else 1)
        .map { }

    private fun Map<String, Any>.with(
        changes: Map<String, Any?>,
    ): Map<String, Any> = buildMap {
        putAll(this@with)
        changes.forEach { (key, value) -> if (value == null) remove(key) else put(key, value) }
    }
}
