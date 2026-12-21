package com.trefilov.lab5mobile.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    val lastSearch: Flow<String> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[SEARCH_KEY] ?: "" }

    suspend fun saveSearch(code: String) {
        dataStore.edit { preferences -> preferences[SEARCH_KEY] = code }
    }

    private companion object {
        val SEARCH_KEY = stringPreferencesKey("last_search")
    }
}
