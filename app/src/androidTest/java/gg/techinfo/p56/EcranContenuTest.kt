package gg.techinfo.p56

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import gg.techinfo.p56.ui.screen.DebutScreen
import org.junit.Rule
import org.junit.Test

//vérifier automatiquement que DebutScreen affiche bien « Se connecter » et « Créer un compte ». Si quelqu'un change ou supprime un bouton par erreur, le test devient rouge.
class EcranContenuTest {

    //dit à JUnit « avant chaque test, démarre cet outil, et après, ferme-le »
    @get:Rule

    //crée l'outil qui permet de dessiner du Compose dans un test, de chercher des éléments (onNodeWithText) et d'attendre que l'écran soit prêt
    val rule = createComposeRule()

    @Test
    fun debutAfficheLesDeuxBoutons() {

        // Affiche l'écran DebutScreen seul. Les {} sont des actions vides : on ne teste pas les clics ici
        rule.setContent { DebutScreen(onConnexion = {}, onInscription = {}) }

        // Cherche l'élément qui contient le texte "Se connecter" et échoue s'il n'est pas visible
        rule.onNodeWithText("Se connecter").assertIsDisplayed()

        // Même vérification pour le bouton "Créer un compte"
        rule.onNodeWithText("Créer un compte").assertIsDisplayed()
    }
}