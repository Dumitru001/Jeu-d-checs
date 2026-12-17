/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 * Portions derived from the course template remain under Apache 2.0
 * (see LICENSE-APACHE.txt).
 */

/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/*
Projet Android Vide pour le cours 420-P56-GG

*/

package gg.techinfo.p56


import gg.techinfo.p56.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import gg.techinfo.p56.ui.screen.AccueilScreen
import gg.techinfo.p56.ui.screen.ConnexionScreen
import gg.techinfo.p56.ui.screen.DebutScreen
import gg.techinfo.p56.ui.screen.InscriptionScreen
import gg.techinfo.p56.ui.screen.PartieScreen
import gg.techinfo.p56.ui.screen.ProfilScreen
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.NavigationBarItemDefaults

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProjetVideTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    var profilId by rememberSaveable { mutableStateOf(0) }
    val large = LocalConfiguration.current.screenWidthDp > 600
    val connecte = route == "accueil" || route == "partie" || route == "profil/{id}"

    val onglets = listOf(
        Triple("accueil", "Puzzle", Icons.Default.Extension),
        Triple("partie", "Jouer", Icons.Default.PlayArrow),
        Triple("profil/{id}", "Profil", Icons.Default.Person)
    )

    fun aller(r: String) {
        nav.navigate(if (r == "profil/{id}") "profil/$profilId" else r) { launchSingleTop = true }
    }

    fun entrer(id: Int) {
        profilId = id
        nav.navigate("profil/$id") { popUpTo("debut") { inclusive = true } }
    }

    fun sortir() {
        nav.navigate("debut") { popUpTo(0) }
    }

    Scaffold(
        bottomBar = {
            if (connecte && !large) {
                NavigationBar(containerColor = Color.Black) {
                    onglets.forEach { (r, nom, icone) ->
                        NavigationBarItem(
                            selected = route == r, onClick = { aller(r) },
                            icon = { Icon(icone, contentDescription = null) }, label = { Text(nom) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                unselectedIconColor = Color.White,
                                unselectedTextColor = Color.White,
                                indicatorColor = Color(0xFF444444)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.padding(padding)) {
            if (connecte && large) {
                NavigationRail {
                    onglets.forEach { (r, nom, icone) ->
                        NavigationRailItem(
                            selected = route == r, onClick = { aller(r) },
                            icon = { Icon(icone, contentDescription = null) }, label = { Text(nom) }
                        )
                    }
                }
            }
            NavHost(nav, startDestination = "debut", modifier = Modifier.weight(1f)) {
                composable("debut") {
                    DebutScreen(
                        onConnexion = { nav.navigate("connexion") },
                        onInscription = { nav.navigate("inscription") }
                    )
                }
                composable("connexion") { ConnexionScreen(onSucces = { entrer(it) }) }
                composable("inscription") { InscriptionScreen(onSucces = { entrer(it) }) }
                composable("accueil") { AccueilScreen(profilId) }
                composable("partie") { PartieScreen(profilId) }
                composable(
                    "profil/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entry ->
                    ProfilScreen(id = entry.arguments!!.getInt("id"), onDeconnexion = { sortir() })
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 600)
@Composable
fun VideLayoutPreview() {
    ProjetVideTheme()  {
        App()
    }
}