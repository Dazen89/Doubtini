package it.dos.doubtini.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import it.dos.doubtini.domain.RecognitionPreferences
import kotlinx.coroutines.flow.map

private val Context.recognitionDataStore by preferencesDataStore(name = "recognition")

class RecognitionDataStore(private val store: DataStore<Preferences>) : RecognitionPreferences {
    constructor(context: Context) : this(context.applicationContext.recognitionDataStore)
    private val key = booleanPreferencesKey("geographic_recognition_enabled")
    // Explicit opt-in; no permission dialog or sensor access on a fresh install.
    override val enabled = store.data.map { it[key] ?: false }
    override suspend fun setEnabled(enabled: Boolean) { store.edit { it[key] = enabled } }
}
