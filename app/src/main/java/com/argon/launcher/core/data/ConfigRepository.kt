package com.argon.launcher.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.argon.launcher.core.model.ArgonConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.argonDataStore: DataStore<Preferences> by preferencesDataStore(name = "argon_config")

class ConfigRepository(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val configKey = stringPreferencesKey("argon_config_json")
    private val backupFile = File(context.filesDir, "argon_backup.json")
    private val writeMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _config = MutableStateFlow(ArgonConfig())
    val config: StateFlow<ArgonConfig> = _config.asStateFlow()

    val configFlow: Flow<ArgonConfig> = context.argonDataStore.data.map { prefs ->
        decodeOrFallback(prefs[configKey])
    }

    init {
        scope.launch {
            val initial = runCatching { configFlow.first() }.getOrElse { loadBackupOrDefault() }
            _config.value = initial
            context.argonDataStore.data.collect { prefs ->
                _config.value = decodeOrFallback(prefs[configKey])
            }
        }
    }

    suspend fun update(transform: (ArgonConfig) -> ArgonConfig) {
        writeMutex.withLock {
            val updated = transform(_config.value)
            _config.value = updated
            val encoded = json.encodeToString(updated)
            context.argonDataStore.edit { prefs ->
                prefs[configKey] = encoded
            }
            runCatching { backupFile.writeText(encoded) }
        }
    }

    fun updateAsync(transform: (ArgonConfig) -> ArgonConfig) {
        scope.launch { update(transform) }
    }

    fun exportConfigJson(): String = json.encodeToString(_config.value)

    suspend fun importConfigJson(raw: String): Result<Unit> = runCatching {
        val parsed = json.decodeFromString<ArgonConfig>(raw)
        update { parsed }
    }

    suspend fun resetToDefaults() {
        update { ArgonConfig() }
    }

    private fun decodeOrFallback(raw: String?): ArgonConfig {
        if (raw.isNullOrBlank()) return loadBackupOrDefault()
        return runCatching { json.decodeFromString<ArgonConfig>(raw) }
            .getOrElse { loadBackupOrDefault() }
    }

    private fun loadBackupOrDefault(): ArgonConfig {
        if (!backupFile.exists()) return ArgonConfig()
        return runCatching { json.decodeFromString<ArgonConfig>(backupFile.readText()) }
            .getOrElse { ArgonConfig() }
    }
}
