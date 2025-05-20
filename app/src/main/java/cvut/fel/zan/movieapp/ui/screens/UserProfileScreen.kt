package cvut.fel.zan.movieapp.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.components.*
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import org.koin.androidx.compose.getViewModel

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun UserProfileScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
    userProfile: UserProfile,
    startEditing: () -> Unit,
    onClickBack: () ->  Unit,
//    viewModel: UserProfileEditorViewModel = viewModel ()
) {


    // launcher to pick image

    // Your watched‐movies ViewModel
    val watchedVm: WatchedMoviesViewModel = getViewModel()
    val myMovies = watchedVm.myMovieData.value.collectAsState(initial = emptyList()).value
    val lastWatchedMovie = myMovies.lastOrNull()

    Scaffold(
        topBar    = { UserProfileAppBar(startEditing, onClickBack) },
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            ProfileHeader(
                name        = userProfile.name,
                surname     = userProfile.surname,
                avatarUri   = userProfile.avatarUri,
                onAvatarTap = {  startEditing()  }
            )

            Spacer(modifier = Modifier.height(24.dp))
            ProfileStats(myMovies)
            Spacer(modifier = Modifier.height(24.dp))
            LastWatchedMovie(movie = lastWatchedMovie)
            Spacer(modifier = Modifier.height(24.dp))
            UserAchievements(movies = myMovies)
        }
    }
}
