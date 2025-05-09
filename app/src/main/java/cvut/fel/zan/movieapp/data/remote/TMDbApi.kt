package cvut.fel.zan.movieapp.data.remote

import cvut.fel.zan.movieapp.data.remote.dto.MovieDto
import cvut.fel.zan.movieapp.data.remote.dto.MovieListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TMDbApi {
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "cs-CZ",
        @Query("page") page: Int = 1
    ): Response<MovieListResponse>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "cs-CZ",
        @Query("append_to_response") appendToResponse: String = "credits"
    ): Response<MovieDto>
}

