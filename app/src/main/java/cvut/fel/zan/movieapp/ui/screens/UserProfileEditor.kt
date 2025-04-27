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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.navigation.Routes
import cvut.fel.zan.movieapp.ui.theme.MovieAppTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileEditorScreen(
    saveUserProfile: (UserProfile) -> Unit,
    cancelEditing: () -> Unit,
    viewModel: UserProfileEditorViewModel = viewModel(),
) {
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
                                    surname = userProfile.surname,
                                    preferredGenres = userProfile.preferredGenres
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
    val availableGenres = listOf("Action", "Comedy", "Drama", "Romance", "Horror", "Sci-Fi")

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

        Spacer(modifier = Modifier.height(24.dp))

        // Preferred Genres Section
        Text("Preferred Genres", style = MaterialTheme.typography.titleLarge)

        // Display checkboxes for each genre
        availableGenres.forEach { genre ->
            val isChecked = genre in userProfile.preferredGenres
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { checked ->
                        val newPreferredGenres = if (checked) {
                            userProfile.preferredGenres + genre
                        } else {
                            userProfile.preferredGenres - genre
                        }
                        onScreenEvent(UserProfileEditorEvent.PreferredGenresChanged(newPreferredGenres))
                    }
                )
                Text(genre, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

    }
}

@Preview(showBackground = true)
@Composable
fun UserProfileEditorContentPreview() {
    MovieAppTheme {
        UserProfileEditorContent(
            userProfile = UserProfileUiState(
                name = "Phuc Thinh",
                surname = "Dinh",
                preferredGenres = listOf("Action", "Drama")
            ),
            onScreenEvent = {}, // No-op for preview
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        )
    }
}

