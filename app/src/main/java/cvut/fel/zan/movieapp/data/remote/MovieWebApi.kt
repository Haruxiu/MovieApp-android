package cvut.fel.zan.movieapp.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

private const val BASE_URL = "" // TODO:

val json = Json {
    ignoreUnknownKeys = true
}

private val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .build()

interface MoviesWebApi {

    @GET("movies.json")
    suspend fun getMovies(): Response<GeoJsonMovieCollection>

    companion object {
        @Volatile
        private var INSTANCE: MoviesWebApi? = null

        fun getInstance(): MoviesWebApi {
            return INSTANCE ?: synchronized(this) {
                val instance = retrofit.create(MoviesWebApi::class.java)
                INSTANCE = instance
                instance
            }
        }
    }
}
