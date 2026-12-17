/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.theme

import androidx.compose.ui.graphics.Color

data class BoardTheme(
    val name: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val whiteFill: Color = Color.White,
    val whiteOutline: Color = Color.Black,
    val blackFill: Color = Color.Black,
    val blackOutline: Color = Color.White,
    val background: Color = Color(0xFFFAFAF5),
    val activeTurn: Color = Color.Black
)

val ClassicWood = BoardTheme(
    "Classic Wood", Cream, WalnutBrown,

    //*Pour avoir un meilleur contrat par rapport au board

    //intérieur des pièces blanches et exterieur
    whiteFill = Color(0xFFFFF8E7), whiteOutline = Color(0xFF3B2A1A),

    //intérieur des pièces noires et exterieur
    blackFill = Color(0xFF3B2A1A), blackOutline = Color(0xFF131000),

    //la barre de bas de l'echequier et le fond
    background = Color(0xFFD2A57D), activeTurn = Color(0xFF5C3D24)
)
val OceanSlate = BoardTheme(
    "Ocean Slate", PaleGreyBlue, SteelBlue,
    whiteFill = Color(0xFFFFFFFF), whiteOutline = Color(0xFF1F2D3A),
    blackFill = Color(0xFF1F2D3A), blackOutline = Color(0xFF000817),
    background = Color(0xFF93B4B2), activeTurn = Color(0xFF2F4858)
)
val ForestGreen = BoardTheme(
    "Forest Green", SoftIvory, MossGreen,
    whiteFill = Color(0xFFFFFFFF), whiteOutline = Color(0xFF2B3A1F),
    blackFill = Color(0xFF2B3A1F), blackOutline = Color(0xFF021300),
    background = Color(0xFF96CB83), activeTurn = Color(0xFF3F5B2B)
)

val listeThemes = listOf(ClassicWood, OceanSlate, ForestGreen)

//cherche dans listeThemes le thème dont le name est égal à nom et le retourne
fun themeParNom(nom: String): BoardTheme = listeThemes.find { it.name == nom } ?: ForestGreen