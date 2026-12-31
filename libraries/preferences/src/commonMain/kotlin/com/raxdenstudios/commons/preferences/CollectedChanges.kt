package com.raxdenstudios.commons.preferences

/**
 * Runs [block] and returns its changes without writing them: the last value of each key, or null for a key to remove.
 * The caller applies them only when [block] did not throw.
 */
internal fun collectChanges(
    block: KeyValueStore.Editor.() -> Unit,
): Map<String, Any?> = CollectingEditor().apply(block).changes.toMap()

private class CollectingEditor : KeyValueStore.Editor {

    val changes = mutableMapOf<String, Any?>()

    override fun putString(
        key: String,
        value: String?,
    ) {
        changes[key] = value
    }

    override fun putStringSet(
        key: String,
        values: Set<String>?,
    ) {
        changes[key] = values?.toSet()
    }

    override fun putInt(
        key: String,
        value: Int,
    ) {
        changes[key] = value
    }

    override fun putLong(
        key: String,
        value: Long,
    ) {
        changes[key] = value
    }

    override fun putBoolean(
        key: String,
        value: Boolean,
    ) {
        changes[key] = value
    }

    override fun remove(
        key: String,
    ) {
        changes[key] = null
    }
}
