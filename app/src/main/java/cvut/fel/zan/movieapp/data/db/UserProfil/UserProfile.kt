package cvut.fel.zan.movieapp.data.db.UserProfil

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val surname: String = "",
    val avatarUri: String? = null
) : Parcelable