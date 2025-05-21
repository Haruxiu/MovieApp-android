package cvut.fel.zan.movieapp.data.repository

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import cvut.fel.zan.movieapp.data.db.MovieDao
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import cvut.fel.zan.movieapp.utils.scheduleNotification
import kotlinx.coroutines.flow.Flow

class MyMovieListRepository(
    private val movieDao: MovieDao,
    private val context: Context

) {
    @RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
    suspend fun insertMovieInList(myListMovie: MyMoviesModel) {
        movieDao.insertMovieInList( myListMovie)
        if (myListMovie.rating < 3.0) {
            context.scheduleNotification(
                title = "Byl film zklamáním?",
                content = "Zkus jiný žánr, nebo dej filmu druhou šanci."
            )
        }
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