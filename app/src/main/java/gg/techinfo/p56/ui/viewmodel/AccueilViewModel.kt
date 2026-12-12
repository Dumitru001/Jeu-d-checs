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
    private val board = Board()
    private var solution: List<String> = emptyList()
    private var etape = 0

    private val _texte = MutableStateFlow("Chargement...")
    val texte = _texte.asStateFlow()

    private val _cases = MutableStateFlow<List<String>>(emptyList())
    val cases = _cases.asStateFlow()

    private val _tourBlancs = MutableStateFlow(true)
    val tourBlancs = _tourBlancs.asStateFlow()

    private val _selection = MutableStateFlow<Int?>(null)
    val selection = _selection.asStateFlow()

    private val _coupsPossibles = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val coupsPossibles = _coupsPossibles.asStateFlow()

    private val _occupe = MutableStateFlow(false)
    val occupe = _occupe.asStateFlow()

    private val _fin = MutableStateFlow(false)
    val fin = _fin.asStateFlow()

    private val _son = MutableSharedFlow<Int>(extraBufferCapacity = 8)
    val son = _son.asSharedFlow()

    init {
        viewModelScope.launch {
            try {
                val r = LichessApi.service.getDailyPuzzle()
                r.game.pgn.split(" ").filter { it.isNotBlank() }.forEach { board.doMove(it) }
                solution = r.puzzle.solution
                _cases.value = lireCases(board)
                _tourBlancs.value = board.sideToMove == Side.WHITE
                val trait = if (board.sideToMove == Side.WHITE) "Les Blancs" else "Les Noirs"
                _texte.value = "Puzzle du jour (difficulté ${r.puzzle.rating}) : $trait jouent"
            } catch (e: Exception) {
                _texte.value = "Erreur : ${e.message}"
            }
        }
    }

    private fun nomCase(index: Int) = Square.squareAt(index).name.lowercase()

    fun cliquer(index: Int) {
        if (_occupe.value || _fin.value || solution.isEmpty()) return
        val depart = _selection.value
        if (depart == null) {
            val piece = board.getPiece(Square.squareAt(index))
            if (piece != com.github.bhlangonijr.chesslib.Piece.NONE && piece.pieceSide == board.sideToMove) {
                _selection.value = index
                _coupsPossibles.value = coupsDe(board, index)
                _son.tryEmit(R.raw.on)
            }
        } else {
            val legal = _coupsPossibles.value.containsKey(index)
            _selection.value = null
            _coupsPossibles.value = emptyMap()
            val attendu = solution[etape]
            if (nomCase(depart) + nomCase(index) == attendu.take(4)) {
                jouer(attendu)
                if (!_fin.value) repondre()
            } else {
                _son.tryEmit(if (legal) R.raw.fail else R.raw.off)
            }
        }
    }

    fun indice() {
        if (_occupe.value || _fin.value || solution.isEmpty()) return
        val depart = Square.valueOf(solution[etape].take(2).uppercase()).ordinal
        _selection.value = depart
        _coupsPossibles.value = coupsDe(board, depart)
        _son.tryEmit(R.raw.on)
    }

    private fun jouer(uci: String) {
        val coup = Move(uci, board.sideToMove)
        val prise = estPrise(board, coup)
        board.doMove(coup)
        _cases.value = lireCases(board)
        _tourBlancs.value = board.sideToMove == Side.WHITE
        etape++
        if (etape >= solution.size) {
            _fin.value = true
            _son.tryEmit(R.raw.mate)
        } else {
            _son.tryEmit(if (prise) sonEat() else sonMove())
        }
    }

    private fun repondre() {
        _occupe.value = true
        viewModelScope.launch {
            delay(1500)
            val uci = solution[etape]
            val depart = Square.valueOf(uci.take(2).uppercase()).ordinal
            _selection.value = depart
            _coupsPossibles.value = coupsDe(board, depart)
            _son.tryEmit(R.raw.on)
            delay(2000)
            _selection.value = null
            _coupsPossibles.value = emptyMap()
            jouer(uci)
            _occupe.value = false
        }
    }
}