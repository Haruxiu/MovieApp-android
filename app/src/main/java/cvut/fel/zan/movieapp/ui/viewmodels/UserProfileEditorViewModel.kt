package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import cvut.fel.zan.movieapp.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UserProfileUiState(
    val name: String = "",
    val surname: String = "",
    val preferredGenres: List<String> = emptyList()
)

sealed class UserProfileEditorEvent {
    data class NameChanged(val newName: String) : UserProfileEditorEvent()
    data class SurnameChanged(val newSurname: String) : UserProfileEditorEvent()
    data class PreferredGenresChanged(val newPreferredGenres: List<String>) :UserProfileEditorEvent()
}

class UserProfileEditorViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val route : Routes.UserProfileEditor = savedStateHandle.toRoute()

    private val _userProfile = MutableStateFlow(
        UserProfileUiState(
            route.name,
            route.surname,
            route.preferredGenres
        )
    )

    val userProfile = _userProfile.asStateFlow()

    fun onEvent(event: UserProfileEditorEvent): Unit {
        when (event) {
            is UserProfileEditorEvent.NameChanged -> {
                _userProfile.value = _userProfile.value.copy(
                    name = event.newName
                )
            }
            is UserProfileEditorEvent.SurnameChanged -> {
                _userProfile.update {
                    _userProfile.value.copy(
                        surname = event.newSurname
                    )
                }
            }


            is UserProfileEditorEvent.PreferredGenresChanged -> {
                _userProfile.value = _userProfile.value.copy(
                    preferredGenres = event.newPreferredGenres
                )
            }
        }
    }
}