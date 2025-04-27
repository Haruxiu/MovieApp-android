package cvut.fel.zan.movieapp.data.local;

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class UserProfile(
    val name: String = "",
    val surname: String = "",
    val preferredGenres: List<String> = emptyList()
) : Parcelable
