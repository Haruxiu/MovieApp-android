package cvut.fel.zan.movieapp.ui.viewmodels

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
import cvut.fel.zan.movieapp.data.local.UserProfile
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
    initialProfile: UserProfile,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {


    private val AVATAR_URI_KEY = stringPreferencesKey("avatar_uri")

    private val _userProfile = MutableStateFlow(
        UserProfileUiState(
            name      = initialProfile.name,
            surname   = initialProfile.surname,
            avatarUri = initialProfile.avatarUri
        )
    )

    init {
        viewModelScope.launch {
            val storedUri = dataStore.data.first()[AVATAR_URI_KEY]
            _userProfile.update { current: UserProfileUiState ->
                current.copy(avatarUri = storedUri)
            }
        }
    }

    val userProfile: StateFlow<UserProfileUiState> = _userProfile.asStateFlow()

    fun onEvent(event: UserProfileEditorEvent) {
        when (event) {
            is UserProfileEditorEvent.NameChanged -> {
                _userProfile.value = _userProfile.value.copy(name = event.newName)
            }

            is UserProfileEditorEvent.SurnameChanged -> {
                _userProfile.value = _userProfile.value.copy(surname = event.newSurname)
            }

            is UserProfileEditorEvent.AvatarUriChanged -> {
                _userProfile.value = _userProfile.value.copy(avatarUri = event.newUri)
                // Save avatarUri to DataStore
                viewModelScope.launch {
                    dataStore.edit { prefs ->
                        if (event.newUri == null) {
                            prefs.remove(AVATAR_URI_KEY)
                        } else {
                            prefs[AVATAR_URI_KEY] = event.newUri
                        }
                    }
                }
            }
        }
    }
}