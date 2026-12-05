package gg.techinfo.p56

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import gg.techinfo.p56.ui.screen.DebutScreen
import org.junit.Rule
import org.junit.Test

class EcranContenuTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun debutAfficheLesDeuxBoutons() {
        rule.setContent { DebutScreen(onConnexion = {}, onInscription = {}) }
        rule.onNodeWithText("Se connecter").assertIsDisplayed()
        rule.onNodeWithText("Créer un compte").assertIsDisplayed()
    }
}