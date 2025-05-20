package cvut.fel.zan.movieapp.ui.viewmodels

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cvut.fel.zan.movieapp.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.Preferences
import cvut.fel.zan.movieapp.data.local.UserPreferencesKeys
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.data.local.dataStore
import kotlinx.coroutines.flow.first

data class UserProfileUiState(
    val name: String = "",
    val surname: String = "",
    val avatarUri: String? = null

)

sealed class UserProfileEditorEvent {
    data class NameChanged(val newName: String) : UserProfileEditorEvent()
    data class SurnameChanged(val newSurname: String) : UserProfileEditorEvent()
    data class AvatarUriChanged(val newUri: String?) : UserProfileEditorEvent()

}
class UserProfileEditorViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val dataStore: DataStore<Preferences>,
    initialProfile: UserProfile,
) : ViewModel() {

    private val route = try {
        savedStateHandle.toRoute<Routes.UserProfileEditor>()
    } catch (e: Exception) {
        null
    }

    private val _userProfile = MutableStateFlow(
        UserProfileUiState(
            name = route?.name ?: initialProfile.name,
            surname = route?.surname ?: initialProfile.surname,
            avatarUri = initialProfile.avatarUri
        )
    )

    val userProfile: StateFlow<UserProfileUiState> = _userProfile.asStateFlow()

    init {
        viewModelScope.launch {
            val uri = dataStore.data.first()[UserPreferencesKeys.AVATAR_URI]
            _userProfile.update { current ->
                current.copy(avatarUri = uri)
            }
        }
    }

    //    private val _userProfile = MutableStateFlow(
//        UserProfileUiState(
//            name      = initialProfile.name,
//            surname   = initialProfile.surname,
//            avatarUri = initialProfile.avatarUri
//        )
//    )
//
//    init {
//        viewModelScope.launch {
//            val storedUri = dataStore.data.first()[AVATAR_URI_KEY]
//            _userProfile.update { current: UserProfileUiState ->
//                current.copy(avatarUri = storedUri)
//            }
//        }
//    }


//    val userProfile = _userProfile.asStateFlow()

//    val userProfile: StateFlow<UserProfileUiState> = _userProfile.asStateFlow()

    fun onEvent(event: UserProfileEditorEvent) {
        when (event) {
            is UserProfileEditorEvent.NameChanged -> {
                _userProfile.update { it.copy(name = event.newName) }
            }

            is UserProfileEditorEvent.SurnameChanged -> {
                _userProfile.update { it.copy(surname = event.newSurname) }
            }

            is UserProfileEditorEvent.AvatarUriChanged -> {
                _userProfile.update { it.copy(avatarUri = event.newUri) }
                viewModelScope.launch {
                    dataStore.edit { prefs ->
                        if (event.newUri == null) {
                            prefs.remove(UserPreferencesKeys.AVATAR_URI)
                        } else {
                            prefs[UserPreferencesKeys.AVATAR_URI] = event.newUri
                        }
                    }
                }
            }
        }
    }

    fun getCurrentProfile(): UserProfile {
        return UserProfile(
            name = _userProfile.value.name,
            surname = _userProfile.value.surname,
            avatarUri = _userProfile.value.avatarUri
        )
    }
}