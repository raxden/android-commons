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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
class SharedPreferencesKeyValueStoreTest : KeyValueStoreContractTest() {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferencesFolder = File(context.dataDir, "shared_prefs")

    override fun createStore(): KeyValueStore = preferences("store").asKeyValueStore()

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
    fun `Given a folder that cannot be written When edit is called Then it returns false`() {
        val store = createStore()
        preferencesFolder.deleteRecursively()
        preferencesFolder.writeText("a file where the folder should be")

        val isWritten = store.edit { putString("key", "value") }

        assertThat(isWritten).isFalse()
        assertThat(File(preferencesFolder, "store.xml").exists()).isFalse()
        // SharedPreferences changes its memory before the file; the KDoc of KeyValueStore.edit warns about it.
        assertThat(store.getString("key")).isEqualTo("value")
    }

    @Test
    fun `Given a failed write When a later one works Then the failed values are saved too`() {
        val store = createStore()
        preferencesFolder.deleteRecursively()
        preferencesFolder.writeText("a file where the folder should be")
        store.edit { putString("failed", "value") }
        preferencesFolder.delete()

        val isWritten = store.edit { putString("other", "value") }

        assertThat(isWritten).isTrue()
        assertThat(fileText("store")).contains("failed")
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

    private companion object {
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
