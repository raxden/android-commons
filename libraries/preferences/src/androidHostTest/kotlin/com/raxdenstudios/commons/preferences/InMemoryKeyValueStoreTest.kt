package com.raxdenstudios.commons.preferences

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class InMemoryKeyValueStoreTest : KeyValueStoreContractTest() {

    private val store = InMemoryKeyValueStore()

    override fun createStore(): KeyValueStore = store

    override fun editThatFails(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        store.failNextEdit()
        return store.edit(block)
    }

    @Test
    fun `Given failNextEdit When two edits run Then only the first one fails and changes nothing`() {
        store.edit { putString("key", "old") }
        store.failNextEdit()

        assertThat(store.edit { putString("key", "failed") }).isFalse()
        assertThat(store.getString("key")).isEqualTo("old")

        assertThat(store.edit { putString("key", "new") }).isTrue()
        assertThat(store.getString("key")).isEqualTo("new")
    }

    @Test
    fun `Given failNextEdit When a block throws Then the failure waits for the next edit`() {
        store.failNextEdit()

        assertThrows(IllegalStateException::class.java) { store.edit { error("boom") } }

        assertThat(store.edit { putString("key", "value") }).isFalse()
    }

    @Test
    fun `Given a busy collector When the value changes and goes back Then it does not emit`() = runTest {
        val store = createStore()
        val gate = CompletableDeferred<Unit>()
        val values = collectValues(store, gate)

        store.edit { putInt("key", 1) }
        store.edit { remove("key") }
        gate.complete(Unit)

        assertThat(values).containsExactly(0)
    }

    @Test
    fun `Given many coroutines When each one writes its key Then no write is lost`() = runTest {
        List(200) { index ->
            launch(Dispatchers.Default) { store.edit { putInt("key$index", index) } }
        }.joinAll()

        val written = List(200) { index -> store.getInt("key$index", -1) }

        assertThat(written).isEqualTo(List(200) { index -> index })
    }
}
