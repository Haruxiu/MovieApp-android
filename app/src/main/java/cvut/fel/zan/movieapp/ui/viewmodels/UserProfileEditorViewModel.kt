package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.edit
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
import kotlinx.coroutines.flow.collectLatest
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
            avatarUri = route?.avatarUri ?: initialProfile.avatarUri
        )
    )

    val userProfile: StateFlow<UserProfileUiState> = _userProfile.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.data.collectLatest { prefs ->
                _userProfile.update {
                    it.copy(
                        name = prefs[UserPreferencesKeys.NAME] ?: it.name,
                        surname = prefs[UserPreferencesKeys.SURNAME] ?: it.surname,
                        avatarUri = prefs[UserPreferencesKeys.AVATAR_URI] ?: it.avatarUri
                    )
                }
            }
        }

    }


    fun onEvent(event: UserProfileEditorEvent) {
        when (event) {
            is UserProfileEditorEvent.NameChanged -> {
                _userProfile.update { it.copy(name = event.newName) }
                viewModelScope.launch {
                    dataStore.edit { prefs ->
                        prefs[UserPreferencesKeys.NAME] = event.newName
                    }
                }
            }
            is UserProfileEditorEvent.SurnameChanged -> {
                _userProfile.update { it.copy(surname = event.newSurname) }
                viewModelScope.launch {
                    dataStore.edit { prefs ->
                        prefs[UserPreferencesKeys.SURNAME] = event.newSurname
                    }
                }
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
