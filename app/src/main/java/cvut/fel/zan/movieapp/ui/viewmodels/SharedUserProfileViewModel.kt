package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import cvut.fel.zan.movieapp.data.local.UserProfile

class SharedUserProfileViewModel : ViewModel() {

    private val _editingProfile = MutableStateFlow<UserProfile?>(null)
    val editingProfile: StateFlow<UserProfile?> = _editingProfile.asStateFlow()

    fun setEditingProfile(profile: UserProfile) {
        _editingProfile.value = profile
    }

    fun clear() {
        _editingProfile.value = null
    }
}
