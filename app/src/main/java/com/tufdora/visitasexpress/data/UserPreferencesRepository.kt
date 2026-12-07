package com.tufdora.visitasexpress.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tufdora.visitasexpress.model.VisitFilter
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.visitasPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "visitas_preferences",
)

/**
 * Contrato de persistencia para preferencias simples del usuario.
 */
interface UserPreferencesRepository {
    val selectedFilter: Flow<VisitFilter>
    suspend fun setSelectedFilter(filter: VisitFilter)
}

/**
 * Implementación de [UserPreferencesRepository] respaldada por Preferences DataStore.
 */
class DataStoreUserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    constructor(context: Context) : this(context.visitasPreferencesDataStore)

    override val selectedFilter: Flow<VisitFilter> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val savedName = preferences[KEY_SELECTED_FILTER]
            VisitFilter.entries.firstOrNull { it.name == savedName } ?: VisitFilter.TODAS
        }

    override suspend fun setSelectedFilter(filter: VisitFilter) {
        dataStore.edit { preferences ->
            preferences[KEY_SELECTED_FILTER] = filter.name
        }
    }

    private companion object {
        val KEY_SELECTED_FILTER = stringPreferencesKey("selected_filter")
    }
}
