package cvut.fel.zan.movieapp.data.datasource

import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.data.remote.GeoJsonMovieFeature
import cvut.fel.zan.movieapp.data.remote.MoviesWebApi
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import java.io.IOException

class MovieRemoteDatasource(
    private val moviesWebApi: MoviesWebApi
) {
    suspend fun fetchMoviesFromWeb(): ApiCallResult<List<Movie>> {
        val response = moviesWebApi.getMovies()
        return if (response.isSuccessful) {
            response.body()?.let { collection ->
                val movies = collection.features.map { it.toMovieEntity() }
                ApiCallResult.Success(movies)
            } ?: ApiCallResult.Error(IOException("Movie collection is null"))
        } else {
            ApiCallResult.Error(IOException("Failed to fetch movies"))
        }
    }
}

private fun GeoJsonMovieFeature.toMovieEntity(): Movie {
    val props = properties
    return Movie(
        id = props.id,
        title = props.title,
        director = props.director,
        releaseYear = props.releaseYear,
        genre = props.genre,
        rating = props.rating,
        posterUrl = props.posterUrl
    )
}
