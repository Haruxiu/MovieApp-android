package cvut.fel.zan.movieapp.data.local;

import android.os.Parcelable
import cvut.fel.zan.movieapp.data.db.UserProfil.UserProfile
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class UserProfile(
    val name: String = "",
    val surname: String = "",
    val avatarUri: String? = null
) : Parcelable


sealed class ProfileState {
    object Loading : ProfileState()
    data class Success(val profile: UserProfile) : ProfileState()
    data class Error(val message: String) : ProfileState()
}
