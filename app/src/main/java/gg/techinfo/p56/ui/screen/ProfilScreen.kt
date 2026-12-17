/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import gg.techinfo.p56.ui.theme.listeThemes
import gg.techinfo.p56.ui.theme.themeParNom
import gg.techinfo.p56.ui.viewmodel.ProfilViewModel
import java.io.File


@Composable
fun ProfilScreen(id: Int, vm: ProfilViewModel = viewModel(), onDeconnexion: () -> Unit) {
    val profil by remember(id) { vm.profil(id) }.collectAsState(initial = null)
    //si il est en mode modification (edit ou pas)
    var edition by remember { mutableStateOf(false) }
    var nom by remember { mutableStateOf("") }
    var prenom by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var mdp by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf("") }
    //Pour dessiner le menu de choix de theme
    var menuOuvert by remember { mutableStateOf(false) }
    var confirmerSuppression by remember { mutableStateOf(false) }

    // Ouvre l'appareil photo et remplace la photo de profil
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) vm.changerPhoto(id, bitmap)
    }

    val p = profil ?: return

    Column(
        Modifier.fillMaxSize().background(themeParNom(p.themeEchiquier).background)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = File(p.photoPath), contentDescription = "Photo",
            modifier = Modifier.size(120.dp).clip(CircleShape).clickable { camera.launch(null) },
            contentScale = ContentScale.Crop
        )
        if (!edition) {
            Text("${p.prenom} ${p.nom}", style = MaterialTheme.typography.headlineSmall)
            Text("Rôle : ${p.role}")
            Spacer(Modifier.height(50.dp))
            Text("Thème")
            Box(Modifier.width(150.dp)) {
                Button(
                    onClick = { menuOuvert = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White)
                ) { Text(p.themeEchiquier) }
                DropdownMenu(
                    expanded = menuOuvert,
                    onDismissRequest = { menuOuvert = false },
                    modifier = Modifier.width(150.dp)
                ) {
                    listeThemes.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t.name, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                            onClick = {
                                vm.modifier(p.copy(themeEchiquier = t.name))
                                menuOuvert = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(50.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pivoter l'échiquier")
                Checkbox(
                    checked = p.pivoterPieces,
                    onCheckedChange = { vm.modifier(p.copy(pivoterPieces = it)) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color.Black,
                        uncheckedColor = Color.Black,
                        checkmarkColor = Color.White
                    )
                )
            }
            Spacer(Modifier.height(50.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        nom = p.nom
                        prenom = p.prenom
                        role = p.role
                        mdp = ""
                        confirmation = ""
                        erreur = ""
                        edition = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue, contentColor = Color.White)
                ) {
                    Text("Modifier le compte", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { confirmerSuppression = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
                ) {
                    Text("Supprimer le compte", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(prenom, { prenom = it }, label = { Text("Prénom") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(role, { role = it }, label = { Text("Rôle") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                mdp, { mdp = it }, label = { Text("Nouveau mot de passe") },
                supportingText = { Text("Laisse vide pour garder l'ancien") },
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                confirmation, { confirmation = it }, label = { Text("Confirmer le mot de passe") },
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
            )
            if (erreur.isNotEmpty()) Text(erreur, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(onClick = { edition = false }) { Text("Annuler") }
                Spacer(Modifier.width(12.dp))
                Button(onClick = {
                    vm.modifierCompte(id, nom.trim(), prenom.trim(), role.trim(), mdp, confirmation) { msg ->
                        if (msg == null) edition = false else erreur = msg
                    }
                }) { Text("Enregistrer") }
            }
        }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text("Supprimer le compte") },
            text = { Text("Cette action est définitive. Ton compte et ta photo seront supprimés.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmerSuppression = false
                    vm.supprimerCompte(id) { onDeconnexion() }
                }) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") }
            }
        )
    }
}
