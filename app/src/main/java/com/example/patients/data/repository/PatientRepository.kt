package com.example.patients.data.repository

import com.example.patients.data.local.PatientDao
import com.example.patients.data.local.UserPreferencesRepository
import com.example.patients.data.local.toEntity
import com.example.patients.data.local.toPatient
import com.example.patients.data.model.ApiError
import com.example.patients.data.model.Patient
import com.example.patients.data.model.PatientRequest
import com.example.patients.data.remote.PatientApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

class PatientRepository(
    private val api: PatientApi,
    private val dao: PatientDao,
    private val prefs: UserPreferencesRepository,
    private val json: Json
) {

    fun observePatients(): Flow<List<Patient>> =
        dao.observerTous().map { entities -> entities.map { it.toPatient() } }

    suspend fun refresh(): Result<Unit> = safeCall {
        val remotePatients = api.getPatients(null)
        dao.remplacerTout(remotePatients.map { it.toEntity() })
        prefs.setDerniereSynchro(System.currentTimeMillis())
    }

    suspend fun createPatient(request: PatientRequest): Result<Patient> =
        safeCall { api.createPatient(request) }

    suspend fun updatePatient(id: String, request: PatientRequest): Result<Patient> =
        safeCall { api.updatePatient(id, request) }

    suspend fun deletePatient(id: String): Result<Unit> = safeCall {
        val response = api.deletePatient(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    private suspend fun <T> safeCall(call: suspend () -> T): Result<T> =
        try {
            Result.success(call())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Result.failure(Exception(messageFrom(e)))
        } catch (e: IOException) {
            Result.failure(Exception("Serveur injoignable. Vérifiez l'adresse et le réseau."))
        } catch (e: SerializationException) {
            Result.failure(Exception("Réponse inattendue du serveur."))
        }

    private fun messageFrom(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val apiError = body?.let { text ->
            runCatching { json.decodeFromString<ApiError>(text) }.getOrNull()
        }
        return when {
            apiError == null -> "Erreur ${e.code()}"
            apiError.erreurs.isNotEmpty() -> apiError.erreurs.joinToString("\n")
            else -> apiError.message
        }
    }
}
