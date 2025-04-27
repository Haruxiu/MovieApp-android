package cvut.fel.zan.movieapp.data.datasource

import cvut.fel.zan.movieapp.data.db.MovieDao
import cvut.fel.zan.movieapp.data.db.MovieEntity
import cvut.fel.zan.movieapp.data.local.Movie
;import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MovieDbDataSource(
    private val movieDao: MovieDao,
) {

    fun getAllMovies() : Flow<List<Movie>> {
        return movieDao.getAllMovies().map { movieEntities ->
            movieEntities.map { e ->
                e.toMovie()
            }
        }
    }

    suspend fun getMovieId(id: Long): Movie {
        return movieDao.getMovieForId(id).toMovie()
    }

    suspend fun insertMovies(playgrounds: List<Movie>) {
        movieDao.insertMovies(
            playgrounds.map { p ->
                p.toMovieEntity()
            }
        )
    }

    suspend fun insertMovie(movie: Movie) {
        movieDao.insertMovie(movie.toMovieEntity())
    }

    suspend fun deleteMovieById(id: Long) {
        movieDao.deleteMovieById(id)
    }

    suspend fun deleteAllMovies() {
        movieDao.deleteAllMovies()
    }

    suspend fun getMovieById(id: Long): Movie {
        return movieDao.getMovieForId(id).toMovie()
    }

    suspend fun updateMovie(movie: Movie) {
        movieDao.updateMovie(movie.toMovieEntity())
    }
}

// Mapper extensions

fun Movie.toMovieEntity(): MovieEntity {
    return MovieEntity(
        id = id,
        title = title,
        director = director,
        releaseYear = releaseYear,
        genre = genre,
        rating = rating,
        posterUrl = posterUrl
    )
}

fun MovieEntity.toMovie(): Movie {
    return Movie(
        id = id,
        title = title,
        director = director,
        releaseYear = releaseYear,
        genre = genre,
        rating = rating,
        posterUrl = posterUrl
    )
}
