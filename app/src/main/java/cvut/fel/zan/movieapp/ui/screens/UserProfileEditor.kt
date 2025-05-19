package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.theme.MovieAppTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileUiState
import org.koin.androidx.compose.getViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileEditorScreen(
    saveUserProfile: (UserProfile) -> Unit,
    cancelEditing: () -> Unit,
    ) {
    val viewModel: UserProfileEditorViewModel = getViewModel()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = cancelEditing) {
                        Icon(Icons.Filled.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            saveUserProfile(
                                UserProfile(
                                    name = userProfile.name,
                                    surname = userProfile.surname
                                )
                            )
                        }
                    ) {
                        Icon(Icons.Filled.Done, contentDescription = "Save")
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        UserProfileEditorContent(
            userProfile = userProfile,
            onScreenEvent = { event -> viewModel.onEvent(event) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
@Composable
fun UserProfileEditorContent(
    userProfile: UserProfileUiState,
    onScreenEvent: (UserProfileEditorEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Name Input
        OutlinedTextField(
            value = userProfile.name,
            onValueChange = { onScreenEvent(UserProfileEditorEvent.NameChanged(it)) },
            label = { Text("First Name") },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        // Surname Input
        OutlinedTextField(
            value = userProfile.surname,
            onValueChange = { onScreenEvent(UserProfileEditorEvent.SurnameChanged(it)) },
            label = { Text("Surname") },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
    }
}
