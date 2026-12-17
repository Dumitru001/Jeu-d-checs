/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import gg.techinfo.p56.ui.viewmodel.AuthViewModel

@Composable
fun ConnexionScreen(vm: AuthViewModel = viewModel(), onSucces: (Int) -> Unit) {
    var nom by remember { mutableStateOf("") }
    var mdp by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
            .padding(top = 48.dp),
        verticalArrangement = Arrangement.Top
    )
    {
        OutlinedTextField(
            nom,
            { nom = it },
            label = { Text("Nom") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            mdp, { mdp = it }, label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
        )
        if (erreur.isNotEmpty()) Text(erreur, color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            vm.connecter(nom, mdp) { id, msg -> if (id != null) onSucces(id) else erreur = msg ?: "" }
        }) { Text("Se connecter") }
    }
}