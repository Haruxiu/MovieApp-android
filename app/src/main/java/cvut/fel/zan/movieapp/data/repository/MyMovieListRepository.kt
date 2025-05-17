package cvut.fel.zan.movieapp.data.repository

import cvut.fel.zan.movieapp.data.db.MovieDao
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import kotlinx.coroutines.flow.Flow

class MyMovieListRepository(
    private val movieDao: MovieDao
) {
    suspend fun insertMovieInList(myListMovie: MyMoviesModel) {
        movieDao.insertMovieInList( myListMovie)
    }

    suspend fun removeFromList(id: Int) {
        movieDao.removeFromList(id)
    }

    suspend fun deleteList() {
        movieDao.deleteList()
    }

    suspend fun exist(id: Int): Int {
        return movieDao.findById(id)
    }

    fun getAllData(): Flow<List<MyMoviesModel>> {
        return movieDao.getAllWatchListData()
    }

    suspend fun rateMovie(movieId: Int, rating: Double?) {
        movieDao.updateMyRating(movieId, rating)
    }

}