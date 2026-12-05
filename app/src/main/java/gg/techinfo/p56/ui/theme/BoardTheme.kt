package gg.techinfo.p56.ui.theme

import androidx.compose.ui.graphics.Color

data class BoardTheme(
    val name: String,
    val lightSquare: Color,
    val darkSquare: Color
)

val ClassicWood = BoardTheme("Classic Wood", Cream, WalnutBrown)
val OceanSlate = BoardTheme("Ocean Slate", PaleGreyBlue, SteelBlue)
val ForestGreen = BoardTheme("Forest Green", SoftIvory, MossGreen)

val listeThemes = listOf(ClassicWood, OceanSlate, ForestGreen)

fun themeParNom(nom: String): BoardTheme = listeThemes.find { it.name == nom } ?: ForestGreen