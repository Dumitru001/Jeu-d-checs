package gg.techinfo.p56.ui.screen


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gg.techinfo.p56.estBlanc
import gg.techinfo.p56.positionDepart
import gg.techinfo.p56.symbole
import gg.techinfo.p56.ui.theme.BoardTheme
import gg.techinfo.p56.ui.theme.ClassicWood
import kotlinx.coroutines.delay
import kotlin.math.abs


fun cheminLibre(position: List<List<Char>>, dl: Int, dc: Int, al: Int, ac: Int): Boolean {
    val pasL = Integer.signum(al - dl)
    val pasC = Integer.signum(ac - dc)
    var l = dl + pasL
    var c = dc + pasC
    while (l != al || c != ac) {
        if (position[l][c] != '.') return false
        l += pasL
        c += pasC
    }
    return true
}

fun pionLegal(position: List<List<Char>>, dl: Int, dc: Int, al: Int, ac: Int): Boolean {
    val piece = position[dl][dc]
    val blanc = estBlanc(piece)
    val direction = if (blanc) -1 else 1
    val ligneDepart = if (blanc) 6 else 1

    // Avancée d'une case tout droit
    if (dc == ac && al == dl + direction && position[al][ac] == '.') return true

    // Avancée de deux cases depuis la position initiale
    if (dc == ac && dl == ligneDepart && al == dl + 2 * direction && position[dl + direction][dc] == '.' && position[al][ac] == '.') return true

    // Capture en diagonale
    if (abs(dc - ac) == 1 && al == dl + direction && position[al][ac] != '.' && estBlanc(position[al][ac]) != blanc) return true

    return false
}

fun coupLegal(position: List<List<Char>>, dl: Int, dc: Int, al: Int, ac: Int): Boolean {
    val piece = position[dl][dc]
    val cible = position[al][ac]

    // On ne peut pas capturer sa propre pièce
    if (cible != '.' && estBlanc(piece) == estBlanc(cible)) return false

    return when (piece.lowercaseChar()) {
        'p' -> pionLegal(position, dl, dc, al, ac)
        'n' -> abs(dl - al) * abs(dc - ac) == 2
        'k' -> abs(dl - al) <= 1 && abs(dc - ac) <= 1
        'r' -> (dl == al || dc == ac) && cheminLibre(position, dl, dc, al, ac)
        'b' -> abs(dl - al) == abs(dc - ac) && cheminLibre(position, dl, dc, al, ac)
        'q' -> ((dl == al || dc == ac) || abs(dl - al) == abs(dc - ac)) &&
                cheminLibre(position, dl, dc, al, ac)
        else -> false
    }
}
@Composable
fun mainMenu(onChoix: (Int) -> Unit){
    Column(modifier = Modifier.padding(40.dp)) {
        Text(text = "Tempory Username")
        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { onChoix(1) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "1")
                    Text(text = "Blitz")
                }
            }
            Button(onClick = { onChoix(3) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "3")
                    Text(text = "Blitz")
                }
            }
            Button(onClick = { onChoix(5) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "5")
                    Text(text = "Blitz")
                }
            }
            Button(onClick = { onChoix(10) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "10")
                    Text(text = "Rapid")
                }
            }
        }
    }
}

@Composable
fun menuMode(onChoix: (String) -> Unit) {
    Column(modifier = Modifier.padding(40.dp)) {
        Text(text = "Tempory Username")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onChoix("puzzle") }) { Text("Puzzle of the day") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { onChoix("2players") }) { Text("2 players") }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { onChoix("stockfish") }) { Text("Stockfish") }
    }
}

@Composable
fun game(minutes: Int, mode: String) {
    var blanc by remember { mutableStateOf(minutes * 60) }
    var noir by remember { mutableStateOf(minutes * 60) }
    var tourBlanc by remember { mutableStateOf(true) }

    var position by remember { mutableStateOf<List<List<Char>>>(positionDepart.map { it.toList() }) }
    var selection by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(tourBlanc) {
        while (blanc > 0 && noir > 0) {
            delay(1000)
            if (tourBlanc) blanc-- else noir--
        }
    }

    fun onCaseClick(ligne: Int, col: Int) {
        val sel = selection
        if (sel == null) {
            val p = position[ligne][col]
            // On ne sélectionne que les pièces du camp qui joue
            if (p != '.' && estBlanc(p) == tourBlanc) selection = Pair(ligne, col)
        } else {
            if (sel == Pair(ligne, col)) { // Reclic = annuler la sélection
                selection = null
                return
            }
            if (coupLegal(position, sel.first, sel.second, ligne, col)) {
                val piece = position[sel.first][sel.second]
                val nouvelle = position.map { it.toMutableList() }
                nouvelle[sel.first][sel.second] = '.'
                nouvelle[ligne][col] = piece
                position = nouvelle
                tourBlanc = !tourBlanc
            }
            selection = null
        }
    }

    val adversaire = if (mode == "stockfish") "Computer" else "Player 2"

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ligneJoueur(nom = adversaire, temps = noir)
        echequier(position, selection, ::onCaseClick)
        ligneJoueur(nom = "Tempory Username", temps = blanc)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { tourBlanc = !tourBlanc }) {
            Text("Changer de tour (Manuel)")
        }
    }
}

@Composable
fun ligneJoueur(nom: String, temps: Int) {
    Row(
        modifier = Modifier
            .width(320.dp)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(nom)
        Text(formatTemps(temps))
    }
}

fun formatTemps(s: Int) = "%02d:%02d".format(s / 60, s % 60)

@Composable
fun echequier(
    position: List<List<Char>>,
    selection: Pair<Int, Int>?,
    onCaseClick: (Int, Int) -> Unit
) {
    Column {
        for (ligne in 0 until 8) {
            Row {
                for (col in 0 until 8) {
                    val claire = (ligne + col) % 2 == 0
                    val estSelection = selection == Pair(ligne, col)
                    val fond = when {
                        estSelection -> Color.Yellow
                        claire -> ClassicWood.lightSquare
                        else -> ClassicWood.darkSquare
                    }
                    val c = position[ligne][col]
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(fond)
                            .clickable { onCaseClick(ligne, col) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = symbole(c),
                            fontSize = 28.sp,
                            color = if (c.isUpperCase()) Color.White else Color.Black
                        )
                    }
                }
            }
        }
    }
}