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
import androidx.datastore.dataStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileEditorScreen(
    saveUserProfile: (UserProfile) -> Unit,
    cancelEditing: () -> Unit,
    viewModel: UserProfileEditorViewModel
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
                            val updatedProfile = viewModel.getCurrentProfile()
                            saveUserProfile(updatedProfile)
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
            onAvatarClick = { launcher.launch("image/*") },
            onNameChanged = { viewModel.onEvent(UserProfileEditorEvent.NameChanged(it)) },
            onSurnameChanged = { viewModel.onEvent(UserProfileEditorEvent.SurnameChanged(it)) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun UserProfileEditorContent(
    userProfile: UserProfileUiState,
    onAvatarClick: () -> Unit,
    onNameChanged: (String) -> Unit,
    onSurnameChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        val avatarPainter =  rememberAsyncImagePainter(model = userProfile.avatarUri)


//        if (userProfile.avatarUri.isNullOrEmpty()) {
//            painterResource(id = R.drawable.profile_placeholder)
//        } else {
//            rememberAsyncImagePainter(model = userProfile.avatarUri)
//        }

        Image(
            painter = avatarPainter,
            contentDescription = "User Avatar",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .clickable(onClick = onAvatarClick)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onAvatarClick) {
            Text("Change Avatar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name Input
        OutlinedTextField(
            value = userProfile.name,
            onValueChange = onNameChanged,
            label = { Text("First Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        // Surname Input
        OutlinedTextField(
            value = userProfile.surname,
            onValueChange = onSurnameChanged,
            label = { Text("Surname") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}
