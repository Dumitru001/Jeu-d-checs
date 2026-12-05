package gg.techinfo.p56.ui.screen

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import gg.techinfo.p56.ui.viewmodel.PartieViewModel
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import gg.techinfo.p56.ui.theme.BoardTheme
import gg.techinfo.p56.ui.theme.ForestGreen
import gg.techinfo.p56.ui.theme.themeParNom
import gg.techinfo.p56.ui.viewmodel.ProfilViewModel

@Composable
fun PartieScreen(
    profilId: Int,
    vm: PartieViewModel = viewModel(),
    profilVm: ProfilViewModel = viewModel()
) {
    val cases by vm.cases.collectAsState()
    val selection by vm.selection.collectAsState()
    val tour by vm.tour.collectAsState()
    val profil by remember(profilId) { profilVm.profil(profilId) }.collectAsState(initial = null)
    val theme = themeParNom(profil?.themeEchiquier ?: "")
    val large = LocalConfiguration.current.screenWidthDp > 600

    if (large) {
        Row(Modifier.padding(16.dp)) {
            Echiquier(cases, selection, { vm.cliquer(it) }, Modifier.weight(1f).widthIn(max = 480.dp), theme)
            Text("Tour : $tour", Modifier.weight(1f).padding(16.dp), style = MaterialTheme.typography.headlineSmall)
        }
    } else {
        Column(Modifier.padding(8.dp)) {
            Text("Tour : $tour", style = MaterialTheme.typography.titleLarge)
            Echiquier(cases, selection, { vm.cliquer(it) }, Modifier.fillMaxWidth(), theme)
        }
    }
}

@Composable
fun Echiquier(
    cases: List<String>,
    selection: Int?,
    onClic: (Int) -> Unit,
    modifier: Modifier,
    theme: BoardTheme = ForestGreen
) {
    Column(modifier) {
        for (rang in 7 downTo 0) {
            Row {
                for (colonne in 0..7) {
                    val index = rang * 8 + colonne
                    val couleur = when {
                        index == selection -> Color.Yellow
                        (rang + colonne) % 2 == 1 -> theme.lightSquare
                        else -> theme.darkSquare
                    }
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f).background(couleur).clickable { onClic(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cases[index], fontSize = 28.sp, color = Color.Black)
                    }
                }
            }
        }
    }
}