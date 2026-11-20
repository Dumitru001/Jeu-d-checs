package gg.techinfo.p56.ui.theme

import androidx.compose.ui.graphics.Color

data class BoardTheme(
    val name: String,
    val lightSquare: Color,
    val darkSquare: Color
)

//NOS THEMES POUR L'échiquier :
val ClassicWood = BoardTheme(
    name = "Classic Wood",
    lightSquare = Cream,
    darkSquare = WalnutBrown
)

val OceanSlate = BoardTheme(
    name = "Ocean Slate",
    lightSquare = PaleGreyBlue,
    darkSquare = SteelBlue
)

val ForestGreen = BoardTheme(
    name = "Forest Green",
    lightSquare = SoftIvory,
    darkSquare = MossGreen
)