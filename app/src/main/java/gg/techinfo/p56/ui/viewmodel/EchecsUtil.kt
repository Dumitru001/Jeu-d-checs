package gg.techinfo.p56.ui.viewmodel

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square

fun lireCases(board: Board): List<String> = (0..63).map { i ->
    val piece = board.getPiece(Square.squareAt(i))
    if (piece == Piece.NONE) "" else symbole(piece.fenSymbol)
}

private fun symbole(fen: String) = when (fen) {
    "K" -> "♔"; "Q" -> "♕"; "R" -> "♖"; "B" -> "♗"; "N" -> "♘"; "P" -> "♙"
    "k" -> "♚"; "q" -> "♛"; "r" -> "♜"; "b" -> "♝"; "n" -> "♞"; "p" -> "♟"
    else -> ""
}