/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Réponse de Lichess : un puzzle = la partie jouée jusqu'à la position + les infos du puzzle
data class PuzzleInfo(val id: String, val rating: Int, val solution: List<String>)
data class GameInfo(val pgn: String) // coups de la partie (jusqu'à la position du puzzle)
data class DailyPuzzleResponse(val game: GameInfo, val puzzle: PuzzleInfo)

// Décrit l'appel réseau (Retrofit génère le code à partir de cette interface)
interface LichessApi {
    // Appelle https://lichess.org/api/puzzle/daily
    // suspend = s'exécute en arrière-plan sans bloquer l'écra
    @GET("api/puzzle/daily")
    suspend fun getDailyPuzzle(): DailyPuzzleResponse

    // *Appelles avec LichessApi.service.getDailyPuzzle() dans AccueilViewModel
    companion object {
        // "by lazy" : l'objet n'est créé qu'au premier usage, puis réutilisé
        val service: LichessApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://lichess.org/")
                //GsonConverterFactory convertit la réponse JSON de Lichess en classes Kotlin (DailyPuzzleResponse, PuzzleInfo
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(LichessApi::class.java)
        }
    }
}
