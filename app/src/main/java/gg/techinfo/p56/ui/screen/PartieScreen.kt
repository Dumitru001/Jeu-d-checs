/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import gg.techinfo.p56.R
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Button
import android.media.SoundPool
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Spacer
import kotlinx.coroutines.flow.Flow
import gg.techinfo.p56.ui.viewmodel.SONS_EAT
import gg.techinfo.p56.ui.viewmodel.SONS_MOVE

//**PAGE JOUER 1VS1
@Composable
fun PartieScreen(
    profilId: Int,
    vm: PartieViewModel = viewModel(),
    profilVm: ProfilViewModel = viewModel()
) {
    val cases by vm.cases.collectAsState()
    val selection by vm.selection.collectAsState()
    val coups by vm.coupsPossibles.collectAsState()
    val tour by vm.tour.collectAsState()
    JouerSons(vm.son)
    val fin by vm.fin.collectAsState()
    val manges by vm.manges.collectAsState()
    val blancsManges = manges.filter { infoPiece(it)?.second == true }
    val noirsManges = manges.filter { infoPiece(it)?.second == false }
    val profil by remember(profilId) { profilVm.profil(profilId) }.collectAsState(initial = null)
    val theme = themeParNom(profil?.themeEchiquier ?: "")
    val pivoter = (profil?.pivoterPieces ?: false) && tour == "Noirs"

    Box(Modifier.fillMaxSize().background(theme.background), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 300.dp).fillMaxWidth().widthIn(max = 480.dp).padding(10.dp)) {
            Points(blancsManges, profil?.pivoterPieces ?: false)
            if (profil?.pivoterPieces != true) Spacer(Modifier.height(3.dp))
            ListeManges(blancsManges, theme, profil?.pivoterPieces ?: false)
            BarreTour(tour == "Noirs", theme)
            Echiquier(cases, selection, { vm.cliquer(it) }, Modifier.fillMaxWidth(), theme, coups, pivoter)
            BarreTour(tour == "Blancs", theme)
            ListeManges(noirsManges, theme, false)
            Points(noirsManges)
        }
        fin?.let { resultat ->
            val mat = resultat != "Partie Nulle"
            EcranFin(if (mat) "Échec et Mat" else resultat, if (mat) resultat else null) { vm.rejouer() }
        }
    }
}

//Dessin de l'echiquier
@Composable
fun Echiquier(
    cases: List<String>,
    selection: Int?,
    onClic: (Int) -> Unit,
    modifier: Modifier,
    theme: BoardTheme = ForestGreen,
    coupsPossibles: Map<Int, Boolean> = emptyMap(),
    pivoter: Boolean = false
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
                        val piece = infoPiece(cases[index])
                        if (piece != null) {
                            val (icone, blanche) = piece
                            Image(
                                painterResource(icone),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(0.85f).rotate(if (pivoter) 180f else 0f),
                                colorFilter = filtreCouleurs(
                                    if (blanche) theme.whiteFill else theme.blackFill,
                                    if (blanche) theme.whiteOutline else theme.blackOutline
                                )
                            )
                        }
                        val prise = coupsPossibles[index]
                        if (prise == false) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color.Yellow)) //Couleur positions valide
                        } else if (prise == true) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color.Red)) //Couleur pour manger piece
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarreTour(actif: Boolean, theme: BoardTheme) {
    Box(
        Modifier.fillMaxWidth().height(4.dp)
            .background(if (actif) theme.activeTurn else theme.background)
    )
}

// pieces of the starting set that are no longer on the board
private fun manges(cases: List<String>, depart: List<String>): List<String> {
    val restantes = cases.toMutableList()
    return depart.filter { !restantes.remove(it) }
}

@Composable
fun ListeManges(pieces: List<String>, theme: BoardTheme, pivoter: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth().rotate(if (pivoter) 180f else 0f)) {
        val taille = maxWidth / 16
        Row(Modifier.height(taille)) {
            pieces.forEach { symbole ->
                val (icone, blanche) = infoPiece(symbole) ?: return@forEach
                Image(
                    painterResource(icone),
                    contentDescription = null,
                    modifier = Modifier.size(taille),
                    colorFilter = filtreCouleurs(
                        if (blanche) theme.whiteFill else theme.blackFill,
                        if (blanche) theme.whiteOutline else theme.blackOutline
                    )
                )
            }
        }
    }
}

private fun valeur(symbole: String): Int = when (symbole) {
    "♙", "♟" -> 1
    "♘", "♗", "♞", "♝" -> 3
    "♖", "♜" -> 5
    "♕", "♛" -> 9
    else -> 0
}

@Composable
fun Points(pieces: List<String>, pivoter: Boolean = false) {
    val total = pieces.sumOf { valeur(it) }
    Text(
        if (pieces.isEmpty()) "" else if (total == 1) "1 point" else "$total points",
        fontSize = 12.sp,
        modifier = Modifier.fillMaxWidth().height(16.dp).rotate(if (pivoter) 180f else 0f)
    )
}

private fun infoPiece(symbole: String): Pair<Int, Boolean>? = when (symbole) {
    "♔" -> R.drawable.roi to true
    "♕" -> R.drawable.reine to true
    "♖" -> R.drawable.tour to true
    "♗" -> R.drawable.fou to true
    "♘" -> R.drawable.chevalier to true
    "♙" -> R.drawable.pion to true
    "♚" -> R.drawable.roi to false
    "♛" -> R.drawable.reine to false
    "♜" -> R.drawable.tour to false
    "♝" -> R.drawable.fou to false
    "♞" -> R.drawable.chevalier to false
    "♟" -> R.drawable.pion to false
    else -> null
}

private fun filtreCouleurs(remplissage: Color, contour: Color): ColorFilter {
    val dr = contour.red - remplissage.red
    val dg = contour.green - remplissage.green
    val db = contour.blue - remplissage.blue
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                dr * 0.299f, dr * 0.587f, dr * 0.114f, 0f, remplissage.red * 255f,
                dg * 0.299f, dg * 0.587f, dg * 0.114f, 0f, remplissage.green * 255f,
                db * 0.299f, db * 0.587f, db * 0.114f, 0f, remplissage.blue * 255f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
}

@Composable
fun JouerSons(sons: Flow<Int>) {
    val context = LocalContext.current
    val pool = remember { SoundPool.Builder().setMaxStreams(4).build() }
    val ids = remember {
        (listOf(R.raw.on, R.raw.off, R.raw.mate, R.raw.draw, R.raw.fail) + SONS_MOVE + SONS_EAT)
            .associateWith { pool.load(context, it, 1) }
    }
    LaunchedEffect(Unit) {
        sons.collect { ids[it]?.let { id -> pool.play(id, 1f, 1f, 1, 0, 1f) } }
    }
    DisposableEffect(Unit) { onDispose { pool.release() } }
}

@Composable
fun EcranFin(titre: String, sousTitre: String?, onRejouer: (() -> Unit)?) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable { },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titre, color = Color.White, fontSize = 32.sp)
            if (sousTitre != null) Text(sousTitre, color = Color.White, fontSize = 20.sp)
            if (onRejouer != null) {
                Button(onClick = onRejouer, modifier = Modifier.padding(top = 24.dp)) { Text("Rejouer") }
            }
        }
    }
}