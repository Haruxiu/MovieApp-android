package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

@Composable
fun UserProfileScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
    userProfile: UserProfile,
    startEditing: () -> Unit,
) {
    Scaffold(
        topBar = { UserProfileAppBar(startEditing) },
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        UserProfileContent(
            userProfile = userProfile,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileAppBar(
    startEditing: () -> Unit,
    logout: () -> Unit = {},
) {
    TopAppBar(
        title = { Text("User Profile") },
        actions = {
            IconButton(onClick = startEditing) {
                Icon(
                    painter = painterResource(R.drawable.edit_24px),
                    contentDescription = "Edit user profile"
                )
            }
            IconButton(onClick = logout) {
                Icon(
                    painter = painterResource(R.drawable.logout_24px),
                    contentDescription = "Log out"
                )
            }
        }
    )
}

@Composable
fun MainBottomNavigation(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
) {
    NavigationBar {
        mainBottomNavigationItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(item.iconId),
                        contentDescription = item.contentDescription,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(item.label) },
                selected = item.route == currentRoute,
                onClick = item.onClick
            )
        }
    }
}

@Composable
fun UserProfileContent(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    val scrollableColumnState = rememberScrollState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollableColumnState),
    ) {
        Image(
            painter = painterResource(R.drawable.profile_placeholder),
            contentDescription = "User profile picture",
            modifier = Modifier
                .padding(top = 24.dp)
                .height(250.dp)
        )
        Text(
            text = "${userProfile.name} ${userProfile.surname}",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.padding(top = 32.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preferred Genres",
            style = MaterialTheme.typography.titleLarge
        )

        if (userProfile.preferredGenres.isEmpty()) {
            Text(
                text = "No preferred genres set.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            userProfile.preferredGenres.forEach { genre ->
                Text(
                    text = genre,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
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
                surname = "Dinh",
                preferredGenres = listOf("Action", "Comedy")
            ),
            startEditing = {}
        )
    }
}
