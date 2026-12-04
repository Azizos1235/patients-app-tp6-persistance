package com.example.patients.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.patients.data.model.Patient

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey
    val id: String,
    val nom: String,
    val prenom: String,
    val age: Int?,
    val telephone: String?,
    val medecin: String?,
    val statut: String
)

fun Patient.toEntity(): PatientEntity = PatientEntity(
    id = id,
    nom = nom,
    prenom = prenom,
    age = age,
    telephone = telephone,
    medecin = medecin,
    statut = statut
)

fun PatientEntity.toPatient(): Patient = Patient(
    id = id,
    nom = nom,
    prenom = prenom,
    age = age,
    telephone = telephone,
    medecin = medecin,
    statut = statut
)
