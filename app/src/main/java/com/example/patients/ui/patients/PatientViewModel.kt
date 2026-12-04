package com.example.patients.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.patients.PatientsApplication
import com.example.patients.data.local.Parametres
import com.example.patients.data.local.Tri
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.model.Patient
import com.example.patients.data.model.PatientRequest
import com.example.patients.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PatientViewModel(
    private val repository: PatientRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val _horsLigne = MutableStateFlow(false)
    val horsLigne: StateFlow<Boolean> = _horsLigne.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<PatientsUiState> = combine(
        repository.observePatients(),
        prefs.parametres,
        _horsLigne
    ) { patients, parametres, horsLigne ->
        val sortedList = when (parametres.tri) {
            Tri.NOM -> patients.sortedBy { it.nom }
            Tri.AGE -> patients.sortedBy { it.age ?: 0 }
        }
        PatientsUiState.Success(sortedList)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PatientsUiState.Loading
    )

    val derniereSynchroFormatted: StateFlow<String> = prefs.parametres
        .map { parametres ->
            parametres.derniereSynchro?.let { millis ->
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.FRENCH)
                sdf.format(Date(millis))
            } ?: "Jamais"
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "Jamais"
        )

    init {
        rafraichir()
    }

    fun rafraichir() {
        viewModelScope.launch {
            repository.refresh()
                .onSuccess {
                    _horsLigne.value = false
                }
                .onFailure { e ->
                    if (e is IOException || e is HttpException || e.cause is IOException) {
                        _horsLigne.value = true
                    }
                    _messages.emit(e.message ?: "Erreur de synchronisation")
                }
        }
    }

    fun addPatient(request: PatientRequest) {
        viewModelScope.launch {
            repository.createPatient(request)
                .onSuccess { patient ->
                    _messages.emit("${patient.prenom} ${patient.nom} ajouté")
                    rafraichir()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Ajout impossible") }
        }
    }

    fun updatePatient(id: String, request: PatientRequest) {
        viewModelScope.launch {
            repository.updatePatient(id, request)
                .onSuccess {
                    _messages.emit("Patient modifié")
                    rafraichir()
                }
                .onFailure { e -> _messages.emit("Erreur lors de la modification : ${e.message}") }
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            repository.deletePatient(patient.id)
                .onSuccess {
                    _messages.emit("${patient.prenom} ${patient.nom} supprimé")
                    rafraichir()
                }
                .onFailure { e -> _messages.emit(e.message ?: "Suppression impossible") }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as PatientsApplication
                PatientViewModel(app.container.patientRepository, app.container.userPreferencesRepository)
            }
        }
    }
}
