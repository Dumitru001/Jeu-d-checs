package gg.techinfo.p56.ui.viewmodel

import com.github.bhlangonijr.chesslib.move.Move
import androidx.lifecycle.ViewModel
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow


class PartieViewModel : ViewModel() {
    private val board = Board()

    private val _cases = MutableStateFlow(lireCases())
    val cases = _cases.asStateFlow()          // 64 cases, 0 = a1, 63 = h8

    private val _selection = MutableStateFlow<Int?>(null)
    val selection = _selection.asStateFlow()

    private val _tour = MutableStateFlow("Blancs")
    val tour = _tour.asStateFlow()

    private fun lireCases(): List<String> = (0..63).map { i ->
        val piece = board.getPiece(Square.squareAt(i))
        if (piece == Piece.NONE) "" else symbole(piece.fenSymbol)
    }

    private fun symbole(fen: String) = when (fen) {
        "K" -> "♔"; "Q" -> "♕"; "R" -> "♖"; "B" -> "♗"; "N" -> "♘"; "P" -> "♙"
        "k" -> "♚"; "q" -> "♛"; "r" -> "♜"; "b" -> "♝"; "n" -> "♞"; "p" -> "♟"
        else -> ""
    }

    fun cliquer(index: Int) {
        val depart = _selection.value
        if (depart == null) {
            if (_cases.value[index].isNotEmpty()) _selection.value = index
        } else {
            val coup = Move(Square.squareAt(depart), Square.squareAt(index))
            if (board.legalMoves().contains(coup)) {
                board.doMove(coup)
                _cases.value = lireCases()
                _tour.value = if (board.sideToMove == Side.WHITE) "Blancs" else "Noirs"
            }
            _selection.value = null
        }
    }
}