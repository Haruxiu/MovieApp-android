package cvut.fel.zan.movieapp.data.db

import androidx.room.*
import androidx.room.OnConflictStrategy.Companion.REPLACE
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Insert(onConflict = REPLACE)
    suspend fun insertMovieInList(myMoviesModel: MyMoviesModel)

    @Query("DELETE FROM my_movies_table WHERE id =:id")
    suspend fun removeFromList(id: Int)

    @Query("DELETE FROM my_movies_table")
    suspend fun deleteList()

    @Query("SELECT EXISTS (SELECT 1 FROM my_movies_table WHERE id = :id)")
    suspend fun findById(id: Int): Int

    @Query("SELECT * FROM my_movies_table ORDER BY addedOn DESC")
    fun getAllWatchListData(): Flow<List<MyMoviesModel>>

    @Query("UPDATE my_movies_table SET myRating = :rating WHERE id = :id")
    suspend fun updateMyRating(id: Int, rating: Double?)


}

