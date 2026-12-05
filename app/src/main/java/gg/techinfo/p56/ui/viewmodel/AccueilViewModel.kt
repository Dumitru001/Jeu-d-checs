package gg.techinfo.p56.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import gg.techinfo.p56.data.api.LichessApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccueilViewModel : ViewModel() {
    private val _texte = MutableStateFlow("Chargement...")
    val texte = _texte.asStateFlow()

    private val _cases = MutableStateFlow<List<String>>(emptyList())
    val cases = _cases.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val r = LichessApi.service.getDailyPuzzle()
                val board = Board()
                r.game.pgn.split(" ").filter { it.isNotBlank() }.forEach { board.doMove(it) }
                _cases.value = lireCases(board)
                val trait = if (board.sideToMove == Side.WHITE) "Les Blancs" else "Les Noirs"
                _texte.value = "Puzzle du jour (difficulté ${r.puzzle.rating}) : $trait jouent"
            } catch (e: Exception) {
                _texte.value = "Erreur : ${e.message}"
            }
        }
    }
}