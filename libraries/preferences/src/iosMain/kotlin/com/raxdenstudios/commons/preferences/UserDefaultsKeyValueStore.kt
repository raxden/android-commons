package com.raxdenstudios.commons.preferences

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSNumber
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDefaultsDidChangeNotification

/**
 * A [KeyValueStore] over the standard `NSUserDefaults` of the app. Each key is stored as `<name>/<key>`, so stores with
 * different names never share values, and the keys of iOS and of other libraries stay out. Two stores with the same
 * [name] share their values.
 *
 * Use one name for each group of data, as with the files of `SharedPreferences`. [name] cannot be blank or have a `/`:
 * it throws an [IllegalArgumentException].
 *
 * `NSUserDefaults` is weaker than `SharedPreferences`:
 * - It saves to disk some time after [KeyValueStore.edit] returns, and it does not report errors. [KeyValueStore.edit]
 *   always returns true.
 * - It has no transactions. The changes are applied only when the block does not throw, but then key by key.
 * - The values are in the standard defaults of the app, so an app extension does not see them.
 * - [KeyValueStore.observe] sees the changes made in this process. It compares values: if a value changes and goes back
 *   to the old one while the collector is busy, it emits nothing.
 */
fun userDefaultsKeyValueStore(
    name: String,
): KeyValueStore = UserDefaultsKeyValueStore(name)

internal class UserDefaultsKeyValueStore(
    private val name: String,
) : KeyValueStore {

    private val userDefaults = NSUserDefaults.standardUserDefaults

    init {
        require(name.isNotBlank()) { "The name of the store is blank" }
        require(SEPARATOR !in name) { "The name of the store has a $SEPARATOR: $name" }
    }

    override fun contains(
        key: String,
    ): Boolean = read(key) != null

    override fun getString(
        key: String,
    ): String? = userDefaults.stringForKey(storedKey(key))

    override fun getStringSet(
        key: String,
    ): Set<String>? = userDefaults.stringArrayForKey(storedKey(key))?.filterIsInstance<String>()?.toSet()

    override fun getInt(
        key: String,
        default: Int,
    ): Int = readNumber(key)?.toInt() ?: default

    override fun getLong(
        key: String,
        default: Long,
    ): Long = readNumber(key) ?: default

    override fun getBoolean(
        key: String,
        default: Boolean,
    ): Boolean = readNumber(key)?.let { number -> number != 0L } ?: default

    override fun edit(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        collectChanges(block).forEach { (key, value) -> write(storedKey(key), value) }
        return true
    }

    private fun storedKey(
        key: String,
    ): String = "$name$SEPARATOR$key"

    private fun read(
        key: String,
    ): Any? = userDefaults.objectForKey(storedKey(key))

    /**
     * The number or boolean under [key], or null when there is none or it has another type. It reads only once, so a
     * remove at the same time gives the default of the caller and never `0`. Kotlin can box the `NSNumber` of iOS as
     * its own types, so both are checked.
     */
    private fun readNumber(
        key: String,
    ): Long? = when (val value = read(key)) {
        is Boolean -> if (value) 1L else 0L
        is Number -> value.toLong()
        is NSNumber -> value.longLongValue
        else -> null
    }

    /** Sets are stored as sorted arrays: there is no set type, and the same set must always give the same value. */
    private fun write(
        storedKey: String,
        value: Any?,
    ) {
        when (value) {
            null -> userDefaults.removeObjectForKey(storedKey)
            is String -> userDefaults.setObject(value, forKey = storedKey)
            is Set<*> -> userDefaults.setObject(value.filterIsInstance<String>().sorted(), forKey = storedKey)
            is Int -> userDefaults.setInteger(value.toLong(), forKey = storedKey)
            is Long -> userDefaults.setInteger(value, forKey = storedKey)
            is Boolean -> userDefaults.setBool(value, forKey = storedKey)
            else -> error("Type not supported for the key $storedKey")
        }
    }

    /**
     * The notification does not say which key changed, so the value is compared with the last one seen. The first value
     * is read before listening, and [notifications] emits once when it is ready: a change in between is not lost.
     */
    override fun observe(
        key: String,
        emitsOnStart: Boolean,
    ): Flow<Unit> = flow {
        var lastValue = read(key)
        var isEmissionPending = emitsOnStart
        notifications().collect {
            val value = read(key)
            val isChanged = value != lastValue
            lastValue = value
            if (isChanged || isEmissionPending) {
                isEmissionPending = false
                emit(Unit)
            }
        }
    }

    /**
     * Emits when it starts to listen, and after a change in any `NSUserDefaults` of the process. It does not filter by
     * instance, because other code can write the same values with its own `NSUserDefaults`.
     */
    private fun notifications(): Flow<Unit> = callbackFlow {
        val center = NSNotificationCenter.defaultCenter
        val observer = center.addObserverForName(
            name = NSUserDefaultsDidChangeNotification,
            `object` = null,
            queue = null,
        ) { trySend(Unit) }
        trySend(Unit)
        awaitClose { center.removeObserver(observer) }
    }.conflate()

    private companion object {
        const val SEPARATOR = '/'
    }
}
