package com.ribsky.core.storage

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Small values: the settings, the streak, the profile. DataStore keeps them in a file. The app reads them from the
 * memory, so a screen has them at once, and a change is saved in the background.
 */
class Storage(
    context: Context,
    name: String,
    migration: DataMigration<Preferences> = SharedPreferencesMigration(context, name),
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val dataStore = PreferenceDataStoreFactory.create(
        corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
        migrations = listOf(migration),
        scope = scope,
        produceFile = { context.preferencesDataStoreFile(name) }
    )

    // Only the first read may wait for the file
    private val values by lazy { MutableStateFlow(runBlocking { dataStore.data.first() }) }

    // The file always gets all the newest values, so changes that come together need one write
    private val changes = Channel<Unit>(Channel.CONFLATED)

    init {
        scope.launch {
            // An error here comes again at the first read
            runCatching { values }
            // When a write fails, the next one brings its values too
            for (change in changes) runCatching { dataStore.updateData { values.value } }
        }
    }

    val all: Map<Preferences.Key<*>, Any> get() = values.value.asMap()

    operator fun <T> get(key: Preferences.Key<T>): T? = values.value[key]

    /** The value now and after every change. */
    fun <T> observe(key: Preferences.Key<T>): Flow<T?> = values.map { it[key] }.distinctUntilChanged()

    /** Null deletes the value. */
    operator fun <T> set(key: Preferences.Key<T>, value: T?) =
        edit { if (value == null) it.remove(key) else it[key] = value }

    /** For several values that belong together. */
    @Synchronized
    fun edit(action: (MutablePreferences) -> Unit) {
        values.value = values.value.toMutablePreferences().also(action).toPreferences()
        changes.trySend(Unit)
    }

    companion object {

        private val storages = HashMap<String, Storage>()

        /** The files that a sign-out does not clear. DataStore allows one object for a file, so they are kept here. */
        @Synchronized
        fun of(context: Context, name: String): Storage =
            storages.getOrPut(name) { Storage(context.applicationContext, name) }
    }
}
