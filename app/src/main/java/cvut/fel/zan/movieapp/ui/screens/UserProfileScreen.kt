package cvut.fel.zan.movieapp.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.theme.MovieAppTheme
import cvut.fel.zan.movieapp.utils.MainBottomNavigation

@Composable
fun UserProfileScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
    userProfile: UserProfile,
    startEditing: () -> Unit,
    onClickBack: () -> Unit

) {
    Scaffold(
        topBar = { UserProfileAppBar(startEditing,onClickBack) },
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // User info on the side
            UserProfileSideInfo(userProfile = userProfile, modifier = Modifier.weight(0.3f))

            // Main content: User's movie list
            UserProfileContent(userProfile = userProfile, modifier = Modifier.weight(0.7f))
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileAppBar(
    startEditing: () -> Unit,
    onClickBack: () -> Unit

) {
    TopAppBar(
        title = { Text("User Profile") },
        navigationIcon = {
            IconButton(onClick = {
                onClickBack()
            }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            IconButton(onClick = startEditing) {
                Icon(
                    painter = painterResource(R.drawable.edit_24px),
                    contentDescription = "Edit user profile"
                )
            }
        }
    )
}


@Composable
fun UserProfileSideInfo(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.profile_placeholder),
            contentDescription = "User profile picture",
            modifier = Modifier
                .padding(top = 24.dp)
                .height(80.dp)
                .fillMaxWidth()
        )

        Text(
            text = "${userProfile.name} ${userProfile.surname}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top =8.dp)
        )


    }
}

@Composable
fun UserProfileContent(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    val scrollableColumnState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollableColumnState),
    ) {
        Text(
            text = "Movies in your list",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )


    }
}



@Preview(showBackground = true)
@Composable
fun UserProfileScreenPreview() {
    MovieAppTheme {
        UserProfileScreen(
            mainBottomNavigationItems = listOf(),
            currentRoute = "",
            userProfile = UserProfile(
                name = "Phuc Thinh",
                surname = "Dinh"
            ),
            startEditing = {},
            onClickBack = {}
        )
    }
}
