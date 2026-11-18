package com.example.patients.data.repository

import androidx.datastore.core.DataStore
import com.example.patients.data.local.ProfilSoignant
import kotlinx.coroutines.flow.Flow

class ProfilRepository(private val dataStore: DataStore<ProfilSoignant>) {

    val profil: Flow<ProfilSoignant> = dataStore.data

    suspend fun changerSpecialite(s: String) {
        dataStore.updateData { it.copy(specialite = s) }
    }

    // Useful to test, since the name is empty by default
    suspend fun changerNom(n: String) {
        dataStore.updateData { it.copy(nom = n) }
    }
}