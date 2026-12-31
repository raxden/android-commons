package com.raxdenstudios.commons.preferences

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class SharedPreferencesKeyValueStoreTest : KeyValueStoreContractTest() {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferencesFolder = File(context.dataDir, "shared_prefs")

    override fun createStore(): KeyValueStore = preferences("store").asKeyValueStore()

    override fun editThatFails(
        block: KeyValueStore.Editor.() -> Unit,
    ): Boolean {
        breakPreferencesFolder()
        val isWritten = createStore().edit(block)
        repairPreferencesFolder()
        return isWritten
    }

    @Test
    fun `Given a file from an earlier version When it is read through the store Then every type is the same`() {
        preferencesFolder.mkdirs()
        File(preferencesFolder, "existing.xml").writeText(EXISTING_FILE)

        val store = preferences("existing").asKeyValueStore()

        assertThat(store.getString("string")).isEqualTo("text")
        assertThat(store.getStringSet("set")).containsExactly("a", "b")
        assertThat(store.getInt("int", 0)).isEqualTo(3)
        assertThat(store.getLong("long", 0L)).isEqualTo(4L)
        assertThat(store.getBoolean("boolean", false)).isTrue()
    }

    @Test
    fun `Given values written with SharedPreferences When they are read through the store Then they are the same`() {
        val preferences = preferences("plain").apply { writeEveryType() }

        val store = preferences.asKeyValueStore()

        assertThat(store.getString("string")).isEqualTo("text")
        assertThat(store.getStringSet("set")).containsExactly("a", "b")
        assertThat(store.getInt("int", 0)).isEqualTo(3)
        assertThat(store.getLong("long", 0L)).isEqualTo(4L)
        assertThat(store.getBoolean("boolean", false)).isTrue()
    }

    @Test
    fun `Given values written through the store When SharedPreferences reads them Then types and file are the same`() {
        preferences("plain").writeEveryType()

        preferences("store").asKeyValueStore().edit {
            putString("string", "text")
            putStringSet("set", setOf("a", "b"))
            putInt("int", 3)
            putLong("long", 4L)
            putBoolean("boolean", true)
        }

        assertThat(preferences("store").all).isEqualTo(preferences("plain").all)
        assertThat(fileText("store")).isEqualTo(fileText("plain"))
    }

    @Test
    fun `Given a folder that cannot be written When edit is called Then it returns false and keeps nothing`() {
        val store = createStore()
        breakPreferencesFolder()

        val isWritten = store.edit { putString("key", "value") }

        assertThat(isWritten).isFalse()
        assertThat(File(preferencesFolder, "store.xml").exists()).isFalse()
        assertThat("key" in store).isFalse()
    }

    @Test
    fun `Given a failed write When a later one works Then the failed values are not saved`() {
        val store = createStore()
        store.edit { putString("changed", "old") }
        editThatFails {
            putString("changed", "rejected")
            putString("added", "rejected")
        }

        val isWritten = store.edit { putString("other", "value") }

        assertThat(isWritten).isTrue()
        assertThat(store.getString("changed")).isEqualTo("old")
        assertThat("added" in store).isFalse()
        assertThat(fileText("store")).contains(">old<")
        assertThat(fileText("store")).contains("other")
        assertThat(fileText("store")).doesNotContain("added")
        assertThat(fileText("store")).doesNotContain("rejected")
    }

    @Test
    fun `Given values of every type When an edit that changes them fails Then they keep the old values`() {
        val preferences = preferences("store").apply { writeEveryType() }
        val oldValues = preferences.all

        val isWritten = editThatFails {
            putString("string", "rejected")
            putStringSet("set", setOf("c"))
            putInt("int", 30)
            putLong("long", 40L)
            putBoolean("boolean", false)
        }

        assertThat(isWritten).isFalse()
        assertThat(preferences.all).isEqualTo(oldValues)
    }

    @Test
    fun `Given an empty file When an edit that adds every type fails Then no key exists`() {
        val isWritten = editThatFails {
            putString("string", "text")
            putStringSet("set", setOf("a"))
            putInt("int", 3)
            putLong("long", 4L)
            putBoolean("boolean", true)
        }

        assertThat(isWritten).isFalse()
        assertThat(preferences("store").all).isEmpty()
    }

    @Test
    fun `Given values of every type When an edit that removes them fails Then they are back`() {
        val preferences = preferences("store").apply { writeEveryType() }
        val oldValues = preferences.all

        val isWritten = editThatFails {
            putString("string", null)
            putStringSet("set", null)
            remove("int")
            remove("long")
            remove("boolean")
        }

        assertThat(isWritten).isFalse()
        assertThat(preferences.all).isEqualTo(oldValues)
    }

    @Test
    fun `Given a Float from SharedPreferences When an edit that overwrites it fails Then the Float is back`() {
        val preferences = preferences("store")
        preferences.edit().putFloat("float", 1.5f).commit()

        val isWritten = editThatFails { putString("float", "rejected") }

        assertThat(isWritten).isFalse()
        assertThat(preferences.getFloat("float", 0f)).isEqualTo(1.5f)
    }

    @Test
    fun `Given a Float from SharedPreferences When an edit that removes it fails Then the Float is back`() {
        val preferences = preferences("store")
        preferences.edit().putFloat("float", 1.5f).commit()

        val isWritten = editThatFails { remove("float") }

        assertThat(isWritten).isFalse()
        assertThat(preferences.getFloat("float", 0f)).isEqualTo(1.5f)
    }

    @Test
    fun `Given a key that is not in the edit When the edit fails Then it is not written back`() {
        val delegate = preferences("store")
        delegate.edit().putString("untouched", "old").commit()
        val preferences = FailingOncePreferences(delegate) {
            delegate.edit().putString("untouched", "new").commit()
        }

        val isWritten = preferences.asKeyValueStore().edit { putString("key", "rejected") }

        assertThat(isWritten).isFalse()
        assertThat(delegate.getString("untouched", null)).isEqualTo("new")
        assertThat(delegate.contains("key")).isFalse()
    }

    @Test
    fun `Given a failing edit When another store writes the same key from another thread Then its value is kept`() {
        val delegate = preferences("store")
        delegate.edit().putString("key", "old").commit()
        var isOtherWritten = false
        lateinit var otherThread: Thread
        val preferences = FailingOncePreferences(delegate) {
            otherThread.start()
            otherThread.awaitBlockedOrFinished()
        }
        otherThread = Thread {
            isOtherWritten = preferences.asKeyValueStore().edit { putString("key", "other") }
        }

        val isWritten = preferences.asKeyValueStore().edit { putString("key", "rejected") }
        otherThread.join(THREAD_TIMEOUT_MILLIS)

        assertThat(isWritten).isFalse()
        assertThat(isOtherWritten).isTrue()
        assertThat(delegate.getString("key", null)).isEqualTo("other")
    }

    @Test
    fun `Given a key observed When an edit fails Then the last emission reads the old value`() = runTest {
        val store = createStore()
        store.edit { putString("key", "old") }
        val values = mutableListOf<String?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            store.observe("key").collect { values += store.getString("key") }
        }

        editThatFails { putString("key", "rejected") }

        assertThat(values).isNotEmpty()
        assertThat(values.last()).isEqualTo("old")
    }

    @Test
    fun `Given a busy collector When the value changes and goes back Then it emits once`() = runTest {
        val store = createStore()
        val gate = CompletableDeferred<Unit>()
        val values = collectValues(store, gate)

        store.edit { putInt("key", 1) }
        store.edit { remove("key") }
        gate.complete(Unit)

        assertThat(values).containsExactly(0, 0)
    }

    @Test
    fun `Given a key without value observed When the file is cleared Then it emits`() = runTest {
        assertThat(emissionsWhenCleared(value = null)).isNotEmpty()
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun `Given API 28 and a stored key observed When the file is cleared Then it does not emit`() = runTest {
        assertThat(emissionsWhenCleared(value = "value")).isEmpty()
    }

    @Test
    fun `Given a collector When it is cancelled Then its listener is unregistered`() = runTest {
        val preferences = ListenerCountingPreferences(preferences("store"))
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            preferences.asKeyValueStore().observe("key").collect {}
        }
        assertThat(preferences.listeners).hasSize(1)

        job.cancelAndJoin()

        assertThat(preferences.listeners).isEmpty()
    }

    @Test
    fun `Given a collector When the garbage collector runs Then the listener is still alive`() = runTest {
        val store = createStore()
        val emissions = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            store.observe("key").collect(emissions::add)
        }

        System.gc()
        System.runFinalization()
        store.edit { putString("key", "value") }

        assertThat(emissions).hasSize(1)
    }

    private fun TestScope.emissionsWhenCleared(
        value: String?,
    ): List<Unit> {
        val preferences = preferences("store")
        val emissions = mutableListOf<Unit>()
        preferences.edit().putString("key", value).commit()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            preferences.asKeyValueStore().observe("key").collect(emissions::add)
        }
        preferences.edit().clear().commit()
        return emissions
    }

    /** A file where the folder should be, so every write fails. */
    private fun breakPreferencesFolder() {
        preferencesFolder.deleteRecursively()
        preferencesFolder.writeText("a file where the folder should be")
    }

    private fun repairPreferencesFolder() {
        preferencesFolder.delete()
    }

    /** A thread that waits for a lock is blocked, so this ends both with and without a lock in the store. */
    private fun Thread.awaitBlockedOrFinished() {
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(THREAD_TIMEOUT_MILLIS)
        while (state != Thread.State.BLOCKED && state != Thread.State.TERMINATED) {
            check(System.nanoTime() < deadline) { "The thread neither blocked nor finished: $state" }
            Thread.yield()
        }
    }

    private fun preferences(
        name: String,
    ): SharedPreferences = context.getSharedPreferences(name, Context.MODE_PRIVATE)

    private fun fileText(
        name: String,
    ): String = File(preferencesFolder, "$name.xml").readText()

    private fun SharedPreferences.writeEveryType() {
        edit()
            .putString("string", "text")
            .putStringSet("set", setOf("a", "b"))
            .putInt("int", 3)
            .putLong("long", 4L)
            .putBoolean("boolean", true)
            .commit()
    }

    private class ListenerCountingPreferences(
        private val delegate: SharedPreferences,
    ) : SharedPreferences by delegate {

        val listeners = mutableListOf<SharedPreferences.OnSharedPreferenceChangeListener>()

        override fun registerOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener,
        ) {
            listeners += listener
            delegate.registerOnSharedPreferenceChangeListener(listener)
        }

        override fun unregisterOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener,
        ) {
            listeners -= listener
            delegate.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    /**
     * The first `commit` changes the values like a real one, runs [onFailedCommit] and returns false. The next ones
     * work.
     */
    private class FailingOncePreferences(
        private val delegate: SharedPreferences,
        private val onFailedCommit: () -> Unit,
    ) : SharedPreferences by delegate {

        private val isNextCommitFailing = AtomicBoolean(true)

        override fun edit(): SharedPreferences.Editor = FailingEditor(delegate.edit())

        private inner class FailingEditor(
            private val editor: SharedPreferences.Editor,
        ) : SharedPreferences.Editor by editor {

            override fun commit(): Boolean {
                val isFailing = isNextCommitFailing.getAndSet(false)
                val isWritten = editor.commit()
                if (!isFailing) return isWritten
                onFailedCommit()
                return false
            }
        }
    }

    private companion object {
        const val THREAD_TIMEOUT_MILLIS = 10_000L

        /** What Android writes for one value of each type. */
        val EXISTING_FILE = """
            <?xml version='1.0' encoding='utf-8' standalone='yes' ?>
            <map>
                <string name="string">text</string>
                <set name="set">
                    <string>a</string>
                    <string>b</string>
                </set>
                <int name="int" value="3" />
                <long name="long" value="4" />
                <boolean name="boolean" value="true" />
            </map>
        """.trimIndent()
    }
}
