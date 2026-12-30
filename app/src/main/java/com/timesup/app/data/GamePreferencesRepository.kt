package com.timesup.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.timesup.app.domain.model.GameConfig
import com.timesup.app.domain.model.MatchState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException

val Context.timesUpDataStore: DataStore<Preferences> by preferencesDataStore(name = "times_up_prefs")

data class UserPreferences(
    val soundEnabled: Boolean = true,
    val lastWordCount: Int = 40,
    val lastTurnDurationSeconds: Int = 30,
    val team1Name: String = "Équipe 1",
    val team2Name: String = "Équipe 2",
    val seenWordIds: Set<String> = emptySet(),
)

interface GamePreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun saveLastConfig(config: GameConfig)
    suspend fun updateSeenWordIds(ids: Set<String>)
    suspend fun saveMatchSnapshot(state: MatchState)
    suspend fun loadMatchSnapshot(): MatchState?
    suspend fun clearMatchSnapshot()
}

data class SnapshotDecodeResult(
    val matchState: MatchState?,
    val shouldClearStoredSnapshot: Boolean,
)

/**
 * Pure Kotlin serializer and corrupt-data recovery helper for [MatchState] snapshots.
 * Extracted from [DataStoreGamePreferencesRepository] so deserialization and clearing
 * behavior can be unit-tested directly on the JVM without Robolectric.
 */
object MatchSnapshotCodec {

    val defaultJson: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(state: MatchState, json: Json = defaultJson): String =
        json.encodeToString(MatchState.serializer(), state)

    fun decode(rawJson: String?, json: Json = defaultJson): SnapshotDecodeResult {
        if (rawJson.isNullOrBlank()) {
            return SnapshotDecodeResult(
                matchState = null,
                shouldClearStoredSnapshot = false,
            )
        }
        return try {
            SnapshotDecodeResult(
                matchState = json.decodeFromString(MatchState.serializer(), rawJson),
                shouldClearStoredSnapshot = false,
            )
        } catch (_: SerializationException) {
            SnapshotDecodeResult(
                matchState = null,
                shouldClearStoredSnapshot = true,
            )
        } catch (_: IllegalArgumentException) {
            SnapshotDecodeResult(
                matchState = null,
                shouldClearStoredSnapshot = true,
            )
        }
    }

    suspend fun loadAndRecover(
        readRaw: suspend () -> String?,
        clearStored: suspend () -> Unit,
        json: Json = defaultJson,
    ): MatchState? {
        val result = decode(readRaw(), json)
        if (result.shouldClearStoredSnapshot) {
            clearStored()
        }
        return result.matchState
    }
}

class DataStoreGamePreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val json: Json = MatchSnapshotCodec.defaultJson,
) : GamePreferencesRepository {

    private val safeData: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    override val preferences: Flow<UserPreferences> = safeData.map { prefs ->
        UserPreferences(
            soundEnabled = prefs[SOUND_ENABLED] ?: true,
            lastWordCount = prefs[LAST_WORD_COUNT] ?: 40,
            lastTurnDurationSeconds = prefs[LAST_TURN_DURATION_SECONDS] ?: 30,
            team1Name = prefs[TEAM_1_NAME] ?: "Équipe 1",
            team2Name = prefs[TEAM_2_NAME] ?: "Équipe 2",
            seenWordIds = prefs[SEEN_WORD_IDS] ?: emptySet(),
        )
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[SOUND_ENABLED] = enabled
        }
    }

    override suspend fun saveLastConfig(config: GameConfig) {
        dataStore.edit { prefs ->
            prefs[LAST_WORD_COUNT] = config.wordCount
            prefs[LAST_TURN_DURATION_SECONDS] = config.turnDurationSeconds
            prefs[TEAM_1_NAME] = config.team1Name
            prefs[TEAM_2_NAME] = config.team2Name
        }
    }

    override suspend fun updateSeenWordIds(ids: Set<String>) {
        dataStore.edit { prefs ->
            prefs[SEEN_WORD_IDS] = ids
        }
    }

    override suspend fun saveMatchSnapshot(state: MatchState) {
        val encoded = MatchSnapshotCodec.encode(state, json)
        dataStore.edit { prefs ->
            prefs[SAVED_MATCH_SNAPSHOT_JSON] = encoded
        }
    }

    override suspend fun loadMatchSnapshot(): MatchState? = MatchSnapshotCodec.loadAndRecover(
        readRaw = { safeData.first()[SAVED_MATCH_SNAPSHOT_JSON] },
        clearStored = ::clearMatchSnapshot,
        json = json,
    )

    override suspend fun clearMatchSnapshot() {
        dataStore.edit { prefs ->
            prefs.remove(SAVED_MATCH_SNAPSHOT_JSON)
        }
    }

    companion object {
        private val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        private val LAST_WORD_COUNT = intPreferencesKey("last_word_count")
        private val LAST_TURN_DURATION_SECONDS = intPreferencesKey("last_turn_duration_seconds")
        private val TEAM_1_NAME = stringPreferencesKey("team_1_name")
        private val TEAM_2_NAME = stringPreferencesKey("team_2_name")
        private val SEEN_WORD_IDS = stringSetPreferencesKey("seen_word_ids")
        private val SAVED_MATCH_SNAPSHOT_JSON = stringPreferencesKey("saved_match_snapshot_json")
    }
}
