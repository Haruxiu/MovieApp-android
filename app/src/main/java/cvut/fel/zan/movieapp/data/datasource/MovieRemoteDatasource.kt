package cvut.fel.zan.movieapp.data.datasource

import cvut.fel.zan.movieapp.BuildConfig
import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.data.remote.TMDbApi
import cvut.fel.zan.movieapp.data.remote.dto.MovieDto
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import java.io.IOException

class MovieRemoteDatasource(
    private val tmdbApi: TMDbApi
) {
    suspend fun fetchPopularMovies(): ApiCallResult<List<Movie>> {
        return try {
            val response = tmdbApi.getPopularMovies(apiKey = BuildConfig.TMDB_API_KEY)
            if (response.isSuccessful) {
                val movieDtos = response.body()?.results ?: emptyList()
                val movies = movieDtos.map { it.toMovie() }
                ApiCallResult.Success(movies)
            } else {
                ApiCallResult.Error(IOException("Chyba při načítání filmů: ${response.code()}"))
            }
        } catch (e: Exception) {
            ApiCallResult.Error(e)
        }
    }
}

fun MovieDto.toMovie(): Movie {
    val directorName = credits?.crew?.firstOrNull { it.job == "Director" }?.name ?: "Neznámý"

    val releaseYear = release_date.takeIf { it.isNotEmpty() }?.take(4)?.toIntOrNull() ?: 0

    val genreNames = genres?.takeIf { it.isNotEmpty() }?.joinToString(", ") { it.name } ?: "Neznámý"

    val posterUrl = poster_path?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""

    return Movie(
        id = id.toLong(),
        title = title,
        director = directorName,
        releaseYear = releaseYear,
        genre = genreNames,
        rating = vote_average,
        posterUrl = posterUrl
    )
}



