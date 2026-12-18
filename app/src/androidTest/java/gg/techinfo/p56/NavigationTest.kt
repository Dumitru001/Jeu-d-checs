package gg.techinfo.p56

import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import gg.techinfo.p56.ui.screen.DebutScreen
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test

// vérifie que cliquer sur « Se connecter » mène à l'écran connexion. Il utilise un faux écran de connexion, donc il teste la navigation, pas la vrai ConnexionScreen
class NavigationTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun boutonSeConnecterOuvreConnexion() {

        // Variable qui contiendra le "contrôleur de navigation" ; lateinit = on la remplit plus bas
        lateinit var nav: TestNavHostController
        rule.setContent {
            nav = TestNavHostController(LocalContext.current)
            nav.navigatorProvider.addNavigator(ComposeNavigator())
            NavHost(nav, startDestination = "debut") {
                composable("debut") {
                    DebutScreen(onConnexion = { nav.navigate("connexion") }, onInscription = {})
                }
                composable("connexion") { Text("Connexion") }
            }
        }
        rule.onNodeWithText("Se connecter").performClick()
        assertEquals("connexion", nav.currentDestination?.route)
    }
}