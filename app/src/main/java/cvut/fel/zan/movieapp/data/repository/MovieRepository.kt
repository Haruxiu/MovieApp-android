package cvut.fel.zan.movieapp.data.repository

import cvut.fel.zan.movieapp.data.datasource.MovieDbDataSource
import cvut.fel.zan.movieapp.data.datasource.MovieRemoteDatasource
import cvut.fel.zan.movieapp.data.local.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first


class MovieRepository(
    private val movieDbDataSource: MovieDbDataSource,
    private val movieRemoteDataSource: MovieRemoteDatasource,

    ) {

    fun getAllMovies(): Flow<List<Movie>> =
        movieDbDataSource.getAllMovies()

    suspend fun getMovieById(id: Long): Movie =
        movieDbDataSource.getMovieById(id)

    suspend fun insertMovie(movie: Movie) =
        movieDbDataSource.insertMovie(movie)

    suspend fun insertMovies(movies: List<Movie>) =
        movieDbDataSource.insertMovies(movies)

    suspend fun updateMovie(movie: Movie) =
        movieDbDataSource.updateMovie(movie)

    suspend fun deleteMovieById(id: Long) =
        movieDbDataSource.deleteMovieById(id)

    suspend fun deleteAllMovies() =
        movieDbDataSource.deleteAllMovies()

    suspend fun fetchMovies(): ApiCallResult<List<Movie>> {
        return try {
            val movies = movieDbDataSource.getAllMovies().first()
            ApiCallResult.Success(movies)
        } catch (e: Exception) {
            ApiCallResult.Error(e)
        }
    }

    suspend fun fetchAndStorePopularMovies(): ApiCallResult<List<Movie>> {
        return when (val result = movieRemoteDataSource.fetchPopularMovies()) {
            is ApiCallResult.Success -> {
                movieDbDataSource.insertMovies(result.data)
                result
            }
            is ApiCallResult.Error -> result
            else -> ApiCallResult.Error(Exception("Unknown error"))
        }
    }


}
