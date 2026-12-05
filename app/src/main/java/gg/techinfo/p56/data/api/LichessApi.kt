package gg.techinfo.p56.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class PuzzleInfo(val id: String, val rating: Int)
data class GameInfo(val pgn: String)
data class DailyPuzzleResponse(val game: GameInfo, val puzzle: PuzzleInfo)

interface LichessApi {
    @GET("api/puzzle/daily")
    suspend fun getDailyPuzzle(): DailyPuzzleResponse

    companion object {
        val service: LichessApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://lichess.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(LichessApi::class.java)
        }
    }
}