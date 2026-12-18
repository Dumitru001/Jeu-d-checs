/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.viewmodel

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.move.Move
import gg.techinfo.p56.R


fun lireCases(board: Board): List<String> = (0..63).map { i ->
    val piece = board.getPiece(Square.squareAt(i))
    if (piece == Piece.NONE) "" else symbole(piece.fenSymbol)
}

// converti forsyth-ed notation en notation avec symbols au lieu de lettres
private fun symbole(fen: String) = when (fen) {
    "K" -> "♔"; "Q" -> "♕"; "R" -> "♖"; "B" -> "♗"; "N" -> "♘"; "P" -> "♙"
    "k" -> "♚"; "q" -> "♛"; "r" -> "♜"; "b" -> "♝"; "n" -> "♞"; "p" -> "♟"
    else -> ""
}

// Verifie si le coup sur le board est une capture
fun estPrise(board: Board, coup: Move): Boolean = board.getPiece(coup.to) != Piece.NONE


// Map< Int = index du board, bool = si c'est une capture (point rouge) >
fun coupsDe(board: Board, depart: Int): Map<Int, Boolean> {
    val from = Square.squareAt(depart)
    return board.legalMoves().filter { it.from == from }
        .associate { it.to.ordinal to estPrise(board, it) }
}


val SONS_MOVE = listOf(R.raw.move1, R.raw.move2, R.raw.move3)
val SONS_EAT = listOf(R.raw.eat1, R.raw.eat2)

private var dernierMove = 0
private var dernierEat = 0

// choisi id de son qui n'a pas joué la derniere fois
fun sonMove(): Int = SONS_MOVE.filter { it != dernierMove }.random().also { dernierMove = it }
fun sonEat(): Int = SONS_EAT.filter { it != dernierEat }.random().also { dernierEat = it }