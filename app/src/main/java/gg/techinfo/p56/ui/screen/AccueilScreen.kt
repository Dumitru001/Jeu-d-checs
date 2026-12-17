/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button

//*********PAGE PUZZLE
@Composable
fun AccueilScreen(
    profilId: Int,
    vm: AccueilViewModel = viewModel(),
    profilVm: ProfilViewModel = viewModel()
) {
    val texte by vm.texte.collectAsState()
    val cases by vm.cases.collectAsState()
    val tourBlancs by vm.tourBlancs.collectAsState()
    val selection by vm.selection.collectAsState()
    val coups by vm.coupsPossibles.collectAsState()
    val occupe by vm.occupe.collectAsState()
    val fin by vm.fin.collectAsState()
    JouerSons(vm.son)
    val profil by remember(profilId) { profilVm.profil(profilId) }.collectAsState(initial = null)
    val theme = themeParNom(profil?.themeEchiquier ?: "")

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().background(theme.background).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Accueil", style = MaterialTheme.typography.headlineMedium)
            Text(texte)
            Spacer(Modifier.height(16.dp))
            if (cases.isNotEmpty()) {
                Column(Modifier.widthIn(max = 280.dp).fillMaxWidth()) {
                    BarreTour(!tourBlancs, theme)
                    Echiquier(cases, selection, { vm.cliquer(it) }, Modifier.fillMaxWidth(), theme, coups)
                    BarreTour(tourBlancs, theme)
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { vm.indice() }, enabled = selection == null && !occupe && !fin) {
                    Text("Indice")
                }
            }
        }
        if (fin) EcranFin("Puzzle Résolu", null, null)
    }
}