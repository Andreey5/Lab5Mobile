package com.trefilov.lab5mobile

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.trefilov.lab5mobile.data.AppDatabase
import com.trefilov.lab5mobile.data.FlightRepository
import com.trefilov.lab5mobile.data.UserPreferencesRepository

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class FlightApplication : Application() {

    private val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    val flightRepository: FlightRepository by lazy { FlightRepository(database.flightDao()) }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(userDataStore)
    }
}
