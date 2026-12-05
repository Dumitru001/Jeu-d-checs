package gg.techinfo.p56.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import gg.techinfo.p56.ui.theme.themeParNom
import gg.techinfo.p56.ui.viewmodel.AccueilViewModel
import gg.techinfo.p56.ui.viewmodel.ProfilViewModel

@Composable
fun AccueilScreen(
    profilId: Int,
    vm: AccueilViewModel = viewModel(),
    profilVm: ProfilViewModel = viewModel()
) {
    val texte by vm.texte.collectAsState()
    val cases by vm.cases.collectAsState()
    val profil by remember(profilId) { profilVm.profil(profilId) }.collectAsState(initial = null)
    val theme = themeParNom(profil?.themeEchiquier ?: "")

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Accueil", style = MaterialTheme.typography.headlineMedium)
        Text(texte)
        Spacer(Modifier.height(16.dp))
        if (cases.isNotEmpty()) {
            Echiquier(cases, null, {}, Modifier.fillMaxWidth().widthIn(max = 480.dp), theme)
        }
    }
}