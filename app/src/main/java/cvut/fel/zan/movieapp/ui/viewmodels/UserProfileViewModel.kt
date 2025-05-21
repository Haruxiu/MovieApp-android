package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fel.zan.movieapp.data.db.UserProfil.UserProfile
import cvut.fel.zan.movieapp.data.repository.UserProfileRepository
import kotlinx.coroutines.launch
import androidx.compose.runtime.State
import cvut.fel.zan.movieapp.data.local.ProfileState

class UserProfileViewModel(
    private val repository: UserProfileRepository
) : ViewModel() {

    private val _userProfile = mutableStateOf(UserProfile())
    val userProfile: State<UserProfile> = _userProfile

    private val _profileState = mutableStateOf<ProfileState>(ProfileState.Loading)
    val profileState: State<ProfileState> = _profileState

    init {
        loadProfile()
    }

    internal fun loadProfile() {
        viewModelScope.launch {
            try {
                _profileState.value = ProfileState.Loading
                val profile = repository.getProfile() ?: UserProfile()
                _userProfile.value = profile  // Tady aktualizujeme userProfile
                _profileState.value = ProfileState.Success(profile)
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error("Failed to load profile: ${e.message}")
            }
        }
    }

    fun updateProfile(name: String, surname: String, avatarUri: String?) {
        viewModelScope.launch {
            try {
                val currentProfile = _userProfile.value

                val updatedProfile = currentProfile.copy(
                    name = name,
                    surname = surname,
                    avatarUri = avatarUri
                )

                repository.saveProfile(updatedProfile)
                _userProfile.value = updatedProfile
                _profileState.value = ProfileState.Success(updatedProfile)
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error("Failed to update profile: ${e.message}")
            }
        }
    }
}
