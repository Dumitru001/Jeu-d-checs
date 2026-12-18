package gg.techinfo.p56.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import gg.techinfo.p56.R
import gg.techinfo.p56.data.api.LichessApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccueilViewModel : ViewModel() {
    private val board = Board() // la position et les règles (chesslib)
    private var solution: List<String> = emptyList() // coups attendus, reçus de l'API
    private var etape = 0 // index du prochain coup de la solution

    private val _texte = MutableStateFlow("Chargement...") //attente de l'api
    val texte = _texte.asStateFlow() // message affiché en haut

    private val _cases = MutableStateFlow<List<String>>(emptyList())
    val cases = _cases.asStateFlow() // 64 cases à dessiner

    private val _tourBlancs = MutableStateFlow(true)
    val tourBlancs = _tourBlancs.asStateFlow() // à qui le tour (barre de couleur)

    private val _selection = MutableStateFlow<Int?>(null)
    val selection = _selection.asStateFlow() // case sélectionnée (null = aucune)

    private val _coupsPossibles = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val coupsPossibles = _coupsPossibles.asStateFlow() // case -> true si c'est une prise

    private val _occupe = MutableStateFlow(false)
    val occupe = _occupe.asStateFlow()

    private val _fin = MutableStateFlow(false)
    val fin = _fin.asStateFlow() // true quand le puzzle est résolu

    private val _son = MutableSharedFlow<Int>(extraBufferCapacity = 8)
    val son = _son.asSharedFlow()

    // Exécuté à la création : télécharge le puzzle du jour
    init {
        viewModelScope.launch {
            try {
                //Appelle de l'api
                val r = LichessApi.service.getDailyPuzzle()
                // Rejoue tous les coups de la partie pour arriver à la position du puzzle
                r.game.pgn.split(" ").filter { it.isNotBlank() }.forEach { board.doMove(it) }
                solution = r.puzzle.solution
                _cases.value = lireCases(board) // met à jour l'affichage
                _tourBlancs.value = board.sideToMove == Side.WHITE
                val trait = if (board.sideToMove == Side.WHITE) "Les Blancs" else "Les Noirs"
                _texte.value = "Puzzle du jour (difficulté ${r.puzzle.rating}) : $trait jouent"
            } catch (e: Exception) {
                _texte.value = "Erreur : ${e.message}" // pas d'internet, etc.
            }
        }
    }

    // Convertit un index 0..63 en nom de case, ex. 12 -> "e2"
    private fun nomCase(index: Int) = Square.squareAt(index).name.lowercase()

    // Appelé à chaque clic sur une case de l'échiquier
    fun cliquer(index: Int) {
        // Ignore le clic si l'ordinateur joue, si c'est fini ou si le puzzle n'est pas chargé
        if (_occupe.value || _fin.value || solution.isEmpty()) return
        val depart = _selection.value
        if (depart == null) {
            // 1er clic : on choisit une pièce, elle doit être de la couleur qui joue
            val piece = board.getPiece(Square.squareAt(index))
            if (piece != com.github.bhlangonijr.chesslib.Piece.NONE && piece.pieceSide == board.sideToMove) {
                _selection.value = index
                _coupsPossibles.value = coupsDe(board, index) // calcule les points jaunes/rouges
                _son.tryEmit(R.raw.on)
            }
        } else {
            // 2e clic : on choisit la case d'arrivée
            val legal = _coupsPossibles.value.containsKey(index)
            _selection.value = null // on désélectionne dans tous les cas
            _coupsPossibles.value = emptyMap()
            val attendu = solution[etape] // coup que la solution attend
            // Compare départ+arrivée (ex. "e2e4") aux 4 premiers caractères du coup attendu
            if (nomCase(depart) + nomCase(index) == attendu.take(4)) {
                jouer(attendu) // bon coup : on le joue
                if (!_fin.value) repondre() // puis l'ordinateur répond
            } else {
                // Mauvais coup : son "fail" si le coup était légal mais pas le bon, "off" si illégal
                _son.tryEmit(if (legal) R.raw.fail else R.raw.off)
            }
        }
    }

    // Bouton "Indice" : sélectionne la pièce à jouer, sans la déplacer
    fun indice() {
        if (_occupe.value || _fin.value || solution.isEmpty()) return
        val depart = Square.valueOf(solution[etape].take(2).uppercase()).ordinal
        _selection.value = depart
        _coupsPossibles.value = coupsDe(board, depart)
        _son.tryEmit(R.raw.on)
    }

    // Joue un coup UCI sur le plateau et met à jour l'écran et les sons
    private fun jouer(uci: String) {
        val coup = Move(uci, board.sideToMove)
        val prise = estPrise(board, coup) // à calculer AVANT de jouer le coup
        board.doMove(coup)
        _cases.value = lireCases(board)
        _tourBlancs.value = board.sideToMove == Side.WHITE
        etape++ // passe au coup suivant de la solution
        if (etape >= solution.size) {
            _fin.value = true // plus de coups : puzzle résolu
            _son.tryEmit(R.raw.mate)
        } else {
            _son.tryEmit(if (prise) sonEat() else sonMove())
        }
    }

    // Réponse automatique de l'adversaire (coup suivant de la solution)
    private fun repondre() {
        _occupe.value = true // bloque mes clics pendant ce temps
        viewModelScope.launch {
            delay(1500) // petite pause avant de répondre
            val uci = solution[etape]
            val depart = Square.valueOf(uci.take(2).uppercase()).ordinal
            _selection.value = depart // montre la pièce de l'adversaire
            _coupsPossibles.value = coupsDe(board, depart)
            _son.tryEmit(R.raw.on)
            delay(2000) // laisse le temps de la voir
            _selection.value = null
            _coupsPossibles.value = emptyMap()
            jouer(uci)  // joue le coup
            _occupe.value = false  // je peux rejouer
        }
    }
}