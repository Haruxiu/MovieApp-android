package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.theme.MovieAppTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import coil3.compose.rememberAsyncImagePainter
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileUiState
import org.koin.androidx.compose.getViewModel
import org.koin.core.parameter.parametersOf
import cvut.fel.zan.movieapp.R
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileEditorScreen(
    saveUserProfile: (UserProfile) -> Unit,
    cancelEditing: () -> Unit,
    viewModel: UserProfileEditorViewModel = getViewModel ()
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    // Launcher to pick an image from gallery
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        // When user picks an image, update avatarUri in ViewModel
        uri?.let {
            viewModel.onEvent(UserProfileEditorEvent.AvatarUriChanged(it.toString()))
        }
    }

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
                                    avatarUri = userProfile.avatarUri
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
            onScreenEvent = { event ->
                when(event) {
                    is UserProfileEditorEvent.AvatarUriChanged -> {
                        launcher.launch("image/*")
                    }
                    else -> {
                        viewModel.onEvent(event)
                    }
                }
            },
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
        Spacer(modifier = Modifier.height(16.dp))

        val avatarPainter = if (userProfile.avatarUri.isNullOrEmpty()) {
            painterResource(id = R.drawable.profile_placeholder) // your placeholder drawable
        } else {
            rememberAsyncImagePainter(userProfile.avatarUri)
        }

        Image(
            painter = avatarPainter,
            contentDescription = "User Avatar",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .clickable {
                    // trigger picking a new avatar
                    onScreenEvent(UserProfileEditorEvent.AvatarUriChanged(null))
                }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            // trigger picking a new avatar
            onScreenEvent(UserProfileEditorEvent.AvatarUriChanged(null))
        }) {
            Text("Change Avatar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name Input
        OutlinedTextField(
            value = userProfile.name,
            onValueChange = { onScreenEvent(UserProfileEditorEvent.NameChanged(it)) },
            label = { Text("First Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        // Surname Input
        OutlinedTextField(
            value = userProfile.surname,
            onValueChange = { onScreenEvent(UserProfileEditorEvent.SurnameChanged(it)) },
            label = { Text("Surname") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}
