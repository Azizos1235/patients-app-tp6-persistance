package com.example.patients.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patients.data.local.Tri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParametresScreen(
    vm: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory)
) {
    val p by vm.parametres.collectAsStateWithLifecycle()
    val profil by vm.profil.collectAsStateWithLifecycle()

    var nom by remember(profil.nom) { mutableStateOf(profil.nom) }
    var specialite by remember(profil.specialite) { mutableStateOf(profil.specialite) }

    Column(Modifier.padding(16.dp)) {
        Text(
            "Dr ${profil.nom} — ${profil.specialite}",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nom,
            onValueChange = { nom = it },
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = specialite,
            onValueChange = { specialite = it },
            label = { Text("Spécialité") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            vm.changerNom(nom)
            vm.changerSpecialite(specialite)
        }) { Text("Enregistrer") }

        Spacer(Modifier.height(24.dp))
        Text("Trier les patients par")
        Row {
            Tri.entries.forEach { t ->
                FilterChip(
                    selected = p.tri == t,
                    onClick = { vm.choisirTri(t) },
                    label = { Text(t.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Thème sombre", Modifier.weight(1f))
            Switch(
                checked = p.themeSombre,
                onCheckedChange = vm::basculerTheme
            )
        }
    }
}
