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

//Verification de tour et de egalite

class PartieViewModel : ViewModel() {
    private val board = Board() // Board() = ckasse de chesslib , creation de l'objet de cette classe, avec position de depart tout neuf

    private val _cases = MutableStateFlow(lireCases())
    val cases = _cases.asStateFlow()          // 64 cases, 0 = a1, 63 = h8

    private val _selection = MutableStateFlow<Int?>(null) // case choisie au 1er clic
    val selection = _selection.asStateFlow()

    private val _coupsPossibles = MutableStateFlow<Map<Int, Boolean>>(emptyMap()) // points jaunes/rouges
    val coupsPossibles = _coupsPossibles.asStateFlow()

    private val _tour = MutableStateFlow("Blancs") // à qui de jouer
    val tour = _tour.asStateFlow()

    private val _son = MutableSharedFlow<Int>(extraBufferCapacity = 8)  // son à jouer
    val son = _son.asSharedFlow()   // emits the R.raw id of the sound to play

    private val _fin = MutableStateFlow<String?>(null)
    val fin = _fin.asStateFlow()   // null = game going, otherwise "Blanc Gagne" / "Noir Gagne" / "Partie Nulle"

    private val _manges = MutableStateFlow<List<String>>(emptyList())
    val manges = _manges.asStateFlow()   // every captured piece, in order


    // Transforme le plateau chesslib en une liste de 64 textes, un par case
    private fun lireCases(): List<String> = (0..63).map { i -> // pour chaque case de 0 (a1) à 63 (h8)
        val piece = board.getPiece(Square.squareAt(i)) // demande au plateau quelle pièce est sur cette case
        if (piece == Piece.NONE) "" else symbole(piece.fenSymbol) // case vide -> "", sinon le symbole de la pièce
    }

    // Convertit la lettre FEN d'une pièce en symbole Unicode affichable
    // FEN : majuscule = pièce blanche, minuscule = pièce noire
    private fun symbole(fen: String) = when (fen) {
        "K" -> "♔"; "Q" -> "♕"; "R" -> "♖"; "B" -> "♗"; "N" -> "♘"; "P" -> "♙"
        "k" -> "♚"; "q" -> "♛"; "r" -> "♜"; "b" -> "♝"; "n" -> "♞"; "p" -> "♟"
        else -> ""
    }

    fun cliquer(index: Int) {
        val depart = _selection.value
        if (depart == null) {
            // 1er CLIC : choisir une pièce
            val piece = board.getPiece(Square.squareAt(index))
            // RÈGLE DU TOUR : la pièce doit être de la couleur qui joue
            if (piece != Piece.NONE && piece.pieceSide == board.sideToMove) {
                _selection.value = index
                _coupsPossibles.value = coupsDe(board, index) // coups légaux de cette pièce
                _son.tryEmit(R.raw.on)
            }
        } else {
            // 2e CLIC : choisir la destination
            val pion = board.getPiece(Square.squareAt(depart))
            // Un pion qui arrive à la 1re ou 8e rangée est promu
            val promotion = pion.pieceType == PieceType.PAWN && (index / 8 == 7 || index / 8 == 0)
            // Construit le coup; en cas de promotion, la pièce choisie est TOUJOURS une reine
            val coup = Move(
                Square.squareAt(depart), Square.squareAt(index),
                if (!promotion) Piece.NONE else if (pion.pieceSide == Side.WHITE) Piece.WHITE_QUEEN else Piece.BLACK_QUEEN
            )
            // RÈGLE PRINCIPALE : le coup doit être dans la liste des coups légaux
            if (board.legalMoves().contains(coup)) {
                val cible = board.getPiece(coup.to)

                // Détecte la pièce mangée (prise normale, ou prise en passant si le pion change de colonne
                // sans pièce sur la case d'arrivée)
                val mange = when {
                    cible != Piece.NONE -> cible
                    pion.pieceType == PieceType.PAWN && coup.to.file != coup.from.file ->
                        if (pion.pieceSide == Side.WHITE) Piece.BLACK_PAWN else Piece.WHITE_PAWN
                    else -> Piece.NONE
                }
                if (mange != Piece.NONE) _manges.value += symbole(mange.fenSymbol)
                var son = if (mange != Piece.NONE) sonEat() else sonMove()
                board.doMove(coup) // joue le coup; chesslib change le trait
                _cases.value = lireCases() // redessine
                _tour.value = if (board.sideToMove == Side.WHITE) "Blancs" else "Noirs"

                // FIN DE PARTIE : aucun coup légal pour le joueur qui doit jouer
                if (board.legalMoves().isEmpty()) {
                    // Roi attaqué = échec et mat; sinon = pat (nulle)
                    _fin.value = if (!board.isKingAttacked) "Partie Nulle"
                    else if (board.sideToMove == Side.WHITE) "Noir Gagne" else "Blanc Gagne"
                    son = if (_fin.value == "Partie Nulle") R.raw.draw else R.raw.mate
                }
                _son.tryEmit(son)
            } else {
                _son.tryEmit(R.raw.off) // coup refusé
            }
            _selection.value = null // dans tous les cas, on désélectionne
            _coupsPossibles.value = emptyMap()
        }
    }

    fun rejouer() {
        // Recharge la position de départ (notation FEN)
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        _cases.value = lireCases()
        _tour.value = "Blancs"
        _manges.value = emptyList()
        _fin.value = null
    }
}