package gg.techinfo.p56.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Couleurs = lightColorScheme(
    primary = MossGreen,
    secondary = SoftIvory,
    background = Fond
)

@Composable
fun ProjetVideTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Couleurs, content = content)
}