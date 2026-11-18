package com.example.patients.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    val parametres: Flow<Parametres> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            Parametres(
                tri = Tri.valueOf(prefs[Cles.TRI] ?: Tri.NOM.name),
                themeSombre = prefs[Cles.THEME_SOMBRE] ?: false,
                derniereSynchro = prefs[Cles.DERNIERE_SYNCHRO]
            )
        }

    suspend fun setTri(tri: Tri) {
        dataStore.edit { prefs -> prefs[Cles.TRI] = tri.name }
    }

    suspend fun setThemeSombre(actif: Boolean) {
        dataStore.edit { prefs -> prefs[Cles.THEME_SOMBRE] = actif }
    }

    suspend fun setDerniereSynchro(millis: Long) {
        dataStore.edit { prefs -> prefs[Cles.DERNIERE_SYNCHRO] = millis }
    }
}