package com.example.patients.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.Parametres
import com.example.patients.data.local.ProfilSoignant
import com.example.patients.data.local.Tri
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.repository.ProfilRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ParametresViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val profilRepository: ProfilRepository
) : ViewModel() {

    val parametres: StateFlow<Parametres> = userPreferencesRepository.parametres
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Parametres()
        )

    val profil: StateFlow<ProfilSoignant> = profilRepository.profil
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfilSoignant()
        )

    fun choisirTri(tri: Tri) {
        viewModelScope.launch {
            userPreferencesRepository.setTri(tri)
        }
    }

    fun basculerTheme(actif: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeSombre(actif)
        }
    }

    fun changerNom(nom: String) {
        viewModelScope.launch {
            profilRepository.changerNom(nom)
        }
    }

    fun changerSpecialite(specialite: String) {
        viewModelScope.launch {
            profilRepository.changerSpecialite(specialite)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as PatientsApplication
                ParametresViewModel(
                    app.container.userPreferencesRepository,
                    app.container.profilRepository
                )
            }
        }
    }
}
