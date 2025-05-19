package cvut.fel.zan.movieapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.components.LastWatchedMovie
import cvut.fel.zan.movieapp.ui.components.MyRatedMovies
import cvut.fel.zan.movieapp.ui.components.ProfileHeader
import cvut.fel.zan.movieapp.ui.components.ProfileStats
import cvut.fel.zan.movieapp.ui.components.UserProfileAppBar
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import org.koin.androidx.compose.getViewModel
import androidx.compose.runtime.getValue
import cvut.fel.zan.movieapp.ui.components.UserAchievements

@Composable
fun UserProfileScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
    userProfile: UserProfile,
    startEditing: () -> Unit,
    onClickBack: () -> Unit
) {

//    val profileVm: UserProfileEditorViewModel = getViewModel()
//    val userProfileUiState by profileVm.userProfile.collectAsState()

    // ViewModel pro filmy
    val watchedVm: WatchedMoviesViewModel = getViewModel()
    val myMovies = watchedVm.myMovieData.value.collectAsState(initial = emptyList()).value

//    // Launcher pro výběr avataru
//    val galleryLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.GetContent()
//    ) { uri ->
//        uri?.let {
//            profileVm.onEvent(UserProfileEditorEvent.AvatarChanged(it.toString()))
//        }
//    }

    val lastWatchedMovie = myMovies.lastOrNull()


    Scaffold(
        topBar = { UserProfileAppBar(startEditing, onClickBack) },
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            ProfileHeader(userProfile)
            VerticalSpacer24()

            ProfileStats(myMovies)
            VerticalSpacer24()

            LastWatchedMovie(movie = lastWatchedMovie)
            VerticalSpacer24()

            UserAchievements(movies = myMovies)

        }
    }
}



@Composable
fun VerticalSpacer24() {
    Spacer(modifier = Modifier.height(24.dp))
}
