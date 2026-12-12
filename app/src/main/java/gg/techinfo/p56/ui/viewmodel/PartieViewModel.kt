/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.viewmodel

import com.github.bhlangonijr.chesslib.move.Move
import androidx.lifecycle.ViewModel
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.github.bhlangonijr.chesslib.PieceType
import gg.techinfo.p56.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow


class PartieViewModel : ViewModel() {
    private val board = Board()

    private val _cases = MutableStateFlow(lireCases())
    val cases = _cases.asStateFlow()          // 64 cases, 0 = a1, 63 = h8

    private val _selection = MutableStateFlow<Int?>(null)
    val selection = _selection.asStateFlow()

    private val _coupsPossibles = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val coupsPossibles = _coupsPossibles.asStateFlow()

    private val _tour = MutableStateFlow("Blancs")
    val tour = _tour.asStateFlow()

    private val _son = MutableSharedFlow<Int>(extraBufferCapacity = 8)
    val son = _son.asSharedFlow()   // emits the R.raw id of the sound to play

    private val _fin = MutableStateFlow<String?>(null)
    val fin = _fin.asStateFlow()   // null = game going, otherwise "Blanc Gagne" / "Noir Gagne" / "Partie Nulle"

    private val _manges = MutableStateFlow<List<String>>(emptyList())
    val manges = _manges.asStateFlow()   // every captured piece, in order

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
            val piece = board.getPiece(Square.squareAt(index))
            if (piece != Piece.NONE && piece.pieceSide == board.sideToMove) {
                _selection.value = index
                _coupsPossibles.value = coupsDe(board, index)
                _son.tryEmit(R.raw.on)
            }
        } else {
            val pion = board.getPiece(Square.squareAt(depart))
            val promotion = pion.pieceType == PieceType.PAWN && (index / 8 == 7 || index / 8 == 0)
            val coup = Move(
                Square.squareAt(depart), Square.squareAt(index),
                if (!promotion) Piece.NONE else if (pion.pieceSide == Side.WHITE) Piece.WHITE_QUEEN else Piece.BLACK_QUEEN
            )
            if (board.legalMoves().contains(coup)) {
                val cible = board.getPiece(coup.to)
                val mange = when {
                    cible != Piece.NONE -> cible
                    pion.pieceType == PieceType.PAWN && coup.to.file != coup.from.file ->
                        if (pion.pieceSide == Side.WHITE) Piece.BLACK_PAWN else Piece.WHITE_PAWN
                    else -> Piece.NONE
                }
                if (mange != Piece.NONE) _manges.value += symbole(mange.fenSymbol)
                var son = if (mange != Piece.NONE) sonEat() else sonMove()
                board.doMove(coup)
                _cases.value = lireCases()
                _tour.value = if (board.sideToMove == Side.WHITE) "Blancs" else "Noirs"
                if (board.legalMoves().isEmpty()) {
                    _fin.value = if (!board.isKingAttacked) "Partie Nulle"
                    else if (board.sideToMove == Side.WHITE) "Noir Gagne" else "Blanc Gagne"
                    son = if (_fin.value == "Partie Nulle") R.raw.draw else R.raw.mate
                }
                _son.tryEmit(son)
            } else {
                _son.tryEmit(R.raw.off)
            }
            _selection.value = null
            _coupsPossibles.value = emptyMap()
        }
    }

    fun rejouer() {
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        _cases.value = lireCases()
        _tour.value = "Blancs"
        _manges.value = emptyList()
        _fin.value = null
    }
}