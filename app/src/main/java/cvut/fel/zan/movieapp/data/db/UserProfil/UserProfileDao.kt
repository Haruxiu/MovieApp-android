package cvut.fel.zan.movieapp.data.db.UserProfil

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cvut.fel.zan.movieapp.data.db.UserProfil.UserProfile

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun saveProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}