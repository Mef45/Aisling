package io.github.mef45.aisling.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.mef45.aisling.model.ListMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class Settings(
    val collapsedStoreIds: Set<String>,
    val collapsedAisleIds: Set<String>,
    val listMode: ListMode,
)

interface SettingsRepository {
    val settings: Flow<Settings>

    val collapsedStoreIds: Flow<Set<String>>

    suspend fun setStoreCollapsed(storeId: String, collapsed: Boolean)

    val collapsedAisleIds: Flow<Set<String>>

    suspend fun setAisleCollapsed(aisleId: String, collapsed: Boolean)

    val listMode: Flow<ListMode>

    suspend fun setListMode(mode: ListMode)

}

class DefaultSettingsRepository @Inject constructor(
    private val settingsDataStore: DataStore<Preferences>,
) : SettingsRepository {
    private val preferences = settingsDataStore.data
        .catch {
            if (it is IOException) {
                emit(emptyPreferences())
            } else {
                throw it
            }
        }

    private fun readIdSet(key: Preferences.Key<Set<String>>): Flow<Set<String>> {
        return preferences
            .map { preferences -> preferences[key].orEmpty() }
            .distinctUntilChanged()
    }

    private suspend fun updateIdSet(
        key: Preferences.Key<Set<String>>,
        id: String,
        include: Boolean,
    ) {
        settingsDataStore.edit { preferences ->
            val current = preferences[key] ?: emptySet()
            preferences[key] = if (include) current + id else current - id
        }
    }

    override val collapsedStoreIds: Flow<Set<String>> = readIdSet(KEY_COLLAPSED_STORE_IDS)
    override val collapsedAisleIds: Flow<Set<String>> = readIdSet(KEY_COLLAPSED_AISLE_IDS)
    override val listMode: Flow<ListMode> = preferences.map { preferences ->
        ListMode.fromName(preferences[KEY_LIST_MODE])
    }.distinctUntilChanged()

    override val settings: Flow<Settings> = combine(
        collapsedStoreIds,
        collapsedAisleIds,
        listMode
    ) { collapsedStoreIds, collapsedAisleIds, listMode ->
        Settings(
            collapsedStoreIds = collapsedStoreIds,
            collapsedAisleIds = collapsedAisleIds,
            listMode = listMode,
        )
    }

    override suspend fun setStoreCollapsed(storeId: String, collapsed: Boolean) {
        updateIdSet(KEY_COLLAPSED_STORE_IDS, storeId, collapsed)
    }

    override suspend fun setAisleCollapsed(aisleId: String, collapsed: Boolean) {
        updateIdSet(KEY_COLLAPSED_AISLE_IDS, aisleId, collapsed)
    }

    override suspend fun setListMode(mode: ListMode) {
        settingsDataStore.edit { preferences -> preferences[KEY_LIST_MODE] = mode.name }
    }

    private companion object {
        val KEY_COLLAPSED_STORE_IDS = stringSetPreferencesKey(name = "collapsed_store_ids")

        val KEY_COLLAPSED_AISLE_IDS = stringSetPreferencesKey(name = "collapsed_aisle_ids")

        val KEY_LIST_MODE = stringPreferencesKey(name = "list_mode")
    }
}
