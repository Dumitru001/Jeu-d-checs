package gg.techinfo.p56.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import gg.techinfo.p56.ui.viewmodel.ProfilViewModel
import java.io.File
import androidx.compose.runtime.*
import gg.techinfo.p56.ui.theme.listeThemes


@Composable
fun ProfilScreen(id: Int, vm: ProfilViewModel = viewModel(), onDeconnexion: () -> Unit) {
    val profil by vm.profil(id).collectAsState(initial = null)
    var edition by remember { mutableStateOf(false) }
    var nom by remember { mutableStateOf("") }
    var prenom by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var menuOuvert by remember { mutableStateOf(false) }

    val p = profil ?: return

    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = File(p.photoPath), contentDescription = "Photo",
            modifier = Modifier.size(120.dp).clip(CircleShape)
        )
        if (!edition) {
            Text("${p.prenom} ${p.nom}", style = MaterialTheme.typography.headlineSmall)
            Text("Rôle : ${p.role}")
            Spacer(Modifier.height(8.dp))
            Text("Thème de l'échiquier :")
            Box {
                OutlinedButton(onClick = { menuOuvert = true }) { Text(p.themeEchiquier) }
                DropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                    listeThemes.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t.name) },
                            onClick = {
                                vm.modifier(p.copy(themeEchiquier = t.name))
                                menuOuvert = false
                            }
                        )
                    }
                }
            }
        } else {
            OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(prenom, { prenom = it }, label = { Text("Prénom") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(role, { role = it }, label = { Text("Rôle") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                vm.modifier(p.copy(nom = nom, prenom = prenom, role = role))
                edition = false
            }) { Text("Enregistrer") }
        }
    }
}

