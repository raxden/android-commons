package com.raxdenstudios.commons.preferences

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

/** The behaviour every [KeyValueStore] must have. Each implementation runs it with its own [createStore]. */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class KeyValueStoreContractTest {

    /** A store over the data of this test, empty the first time. Every call shares the same data. */
    protected abstract fun createStore(): KeyValueStore

    /** Runs one edit with [block] that cannot be written. Edits after it work again. */
    protected abstract fun editThatFails(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean

    @Test
    fun `Given an empty store When values are read Then null and the defaults are returned`() {
        val store = createStore()

        assertThat("key" in store).isFalse()
        assertThat(store.getString("key")).isNull()
        assertThat(store.getStringSet("key")).isNull()
        assertThat(store.getInt("key", 7)).isEqualTo(7)
        assertThat(store.getLong("key", 8L)).isEqualTo(8L)
        assertThat(store.getBoolean("key", true)).isTrue()
    }

    @Test
    fun `Given values of every type When they are written in one edit Then all of them are read back`() {
        val store = createStore()

        val isWritten = store.writeEveryType()

        assertThat(isWritten).isTrue()
        assertThat(store.getString("string")).isEqualTo("text")
        assertThat(store.getStringSet("set")).containsExactly("a", "b")
        assertThat(store.getInt("int", 0)).isEqualTo(Int.MIN_VALUE)
        assertThat(store.getLong("long", 0L)).isEqualTo(Long.MAX_VALUE)
        assertThat(store.getBoolean("boolean", false)).isTrue()
        assertThat("string" in store).isTrue()
    }

    @Test
    fun `Given an empty text and an empty set When they are written Then they are not taken as missing`() {
        val store = createStore()

        store.edit {
            putString("string", "")
            putStringSet("set", emptySet())
        }

        assertThat(store.getString("string")).isEmpty()
        assertThat(store.getStringSet("set")).isEmpty()
        assertThat("set" in store).isTrue()
    }

    @Test
    fun `Given stored values When null is put or the key is removed Then the keys are gone`() {
        val store = createStore()
        store.writeEveryType()

        store.edit {
            putString("string", null)
            putStringSet("set", null)
            remove("int")
            remove("unknown")
        }

        assertThat("string" in store).isFalse()
        assertThat("set" in store).isFalse()
        assertThat("int" in store).isFalse()
        assertThat("long" in store).isTrue()
    }

    @Test
    fun `Given a key changed twice in one edit When it is written Then the last change wins`() {
        val store = createStore()

        store.edit {
            putString("kept", "first")
            remove("kept")
            putString("kept", "last")
            putString("removed", "first")
            remove("removed")
        }

        assertThat(store.getString("kept")).isEqualTo("last")
        assertThat("removed" in store).isFalse()
    }

    @Test
    fun `Given a block that throws When edit is called Then nothing is written and the error is thrown`() {
        val store = createStore()
        store.edit { putString("old", "value") }

        val error = assertThrows(IllegalStateException::class.java) {
            store.edit {
                putString("new", "value")
                remove("old")
                error("boom")
            }
        }

        assertThat(error).hasMessageThat().isEqualTo("boom")
        assertThat("new" in store).isFalse()
        assertThat(store.getString("old")).isEqualTo("value")
    }

    @Test
    fun `Given stored values When an edit fails Then the store keeps the old values`() {
        val store = createStore()
        store.edit {
            putString("changed", "old")
            putInt("removed", 3)
        }

        val isWritten = editThatFails {
            putString("changed", "new")
            putString("added", "new")
            remove("removed")
        }

        assertThat(isWritten).isFalse()
        assertThat(store.getString("changed")).isEqualTo("old")
        assertThat("added" in store).isFalse()
        assertThat(store.getInt("removed", 0)).isEqualTo(3)
    }

    @Test
    fun `Given a mutable set When it changes after the write Then the stored set stays the same`() {
        val store = createStore()
        val values = mutableSetOf("a")
        store.edit {
            putStringSet("set", values)
            values += "inside the block"
        }

        values += "after the write"

        assertThat(store.getStringSet("set")).containsExactly("a")
    }

    @Test
    fun `Given a set read from the store When it is modified Then the stored set stays the same`() {
        val store = createStore()
        store.edit { putStringSet("set", setOf("a", "b")) }

        (store.getStringSet("set") as MutableSet<String>).add("c")

        assertThat(store.getStringSet("set")).containsExactly("a", "b")
    }

    @Test
    fun `Given a value of another type When it is read Then a ClassCastException is thrown`() {
        val store = createStore()
        store.writeEveryType()

        assertThrows(ClassCastException::class.java) { store.getString("int") }
        assertThrows(ClassCastException::class.java) { store.getStringSet("string") }
        assertThrows(ClassCastException::class.java) { store.getInt("long", 0) }
        assertThrows(ClassCastException::class.java) { store.getLong("int", 0L) }
        assertThrows(ClassCastException::class.java) { store.getBoolean("string", false) }
    }

    @Test
    fun `Given a key observed When stores over the same data change it Then it emits only for that key`() = runTest {
        val store = createStore()
        val emissions = collect(store, key = "key")
        assertThat(emissions).isEmpty()

        store.edit { putString("other", "value") }
        assertThat(emissions).isEmpty()

        store.edit { putString("key", "first") }
        assertThat(emissions).hasSize(1)

        createStore().edit { putString("key", "second") }
        assertThat(emissions).hasSize(2)

        store.edit { remove("key") }
        assertThat(emissions).hasSize(3)
    }

    @Test
    fun `Given a key observed When the same value is written Then it does not emit`() = runTest {
        val store = createStore()
        store.edit { putString("key", "value") }
        val emissions = collect(store, key = "key")

        store.edit { putString("key", "value") }

        assertThat(emissions).isEmpty()
    }

    @Test
    fun `Given emitsOnStart When a key is observed Then it emits once at the start and after each change`() = runTest {
        val store = createStore()
        val emissions = collect(store, key = "key", emitsOnStart = true)
        assertThat(emissions).hasSize(1)

        store.edit { putInt("key", 1) }

        assertThat(emissions).hasSize(2)
    }

    @Test
    fun `Given emitsOnStart When the key changes during the first emission Then it emits again`() = runTest {
        val store = createStore()
        val values = mutableListOf<Int>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            store.observe("key", emitsOnStart = true).collect {
                values += store.getInt("key", 0)
                if (values.size == 1) store.edit { putInt("key", 1) }
            }
        }

        assertThat(values).containsExactly(0, 1).inOrder()
    }

    @Test
    fun `Given a set observed When its content changes Then it emits only for a different content`() = runTest {
        val store = createStore()
        store.edit { putStringSet("set", setOf("a", "b")) }
        val emissions = collect(store, key = "set")

        store.edit { putStringSet("set", setOf("b", "a")) }
        assertThat(emissions).isEmpty()

        store.edit { putStringSet("set", setOf("a", "b", "c")) }
        assertThat(emissions).hasSize(1)
    }

    @Test
    fun `Given a busy collector When the key changes several times Then they are joined in one emission`() = runTest {
        val store = createStore()
        val gate = CompletableDeferred<Unit>()
        val values = collectValues(store, gate)

        store.edit { putInt("key", 1) }
        store.edit { putInt("key", 2) }
        store.edit { putInt("key", 3) }
        assertThat(values).containsExactly(0)
        gate.complete(Unit)

        assertThat(values).containsExactly(0, 3).inOrder()
    }

    @Test
    fun `Given a cancelled collector When the key changes Then it does not emit`() = runTest {
        val store = createStore()
        val emissions = mutableListOf<Unit>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { store.observe("key").collect(emissions::add) }
        store.edit { putInt("key", 1) }

        job.cancelAndJoin()
        store.edit { putInt("key", 2) }

        assertThat(emissions).hasSize(1)
    }

    /** The value of `key` (0 when missing) at the start and at each emission. The first one waits for [gate]. */
    protected fun TestScope.collectValues(
        store: KeyValueStore,
        gate: CompletableDeferred<Unit>,
    ): List<Int> {
        val values = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            store.observe("key", emitsOnStart = true).collect {
                values += store.getInt("key", 0)
                gate.await()
            }
        }
        return values
    }

    private fun TestScope.collect(
        store: KeyValueStore,
        key: String,
        emitsOnStart: Boolean = false,
    ): List<Unit> {
        val emissions = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            store.observe(key, emitsOnStart).collect(emissions::add)
        }
        return emissions
    }

    private fun KeyValueStore.writeEveryType(): Boolean = edit {
        putString("string", "text")
        putStringSet("set", setOf("a", "b"))
        putInt("int", Int.MIN_VALUE)
        putLong("long", Long.MAX_VALUE)
        putBoolean("boolean", true)
    }
}
