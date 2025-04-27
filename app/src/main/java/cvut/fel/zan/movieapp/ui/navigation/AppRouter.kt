package cvut.fel.zan.movieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.*
import androidx.navigation.compose.*
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.screens.*
import cvut.fel.zan.movieapp.ui.viewmodels.SharedUserProfileViewModel
import org.koin.androidx.compose.getViewModel

@Composable
fun AppRouter() {
    val navController = rememberNavController()

    MainAppRouter(
        navController = navController,
        )
}

@Composable
fun MainAppRouter(navController: NavHostController) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val sharedVm: SharedUserProfileViewModel = getViewModel()

    val bottomItems = remember {
        listOf(
            BottomNavigationItem(
                route = Routes.MovieList.route,
                label = "Movies",
                iconId = R.drawable.movie_24px,
                contentDescription = "Movies",
                onClick = { navigate(navController, Routes.MovieList) }
            ),
            BottomNavigationItem(
                route = Routes.UserProfile.route,
                label = "Profile",
                iconId = R.drawable.person_24px,
                contentDescription = "Profile",
                onClick = { navigate(navController, Routes.UserProfile) }
            ),
            BottomNavigationItem(
                route = Routes.RandomMovie.route,
                label = "RandomMovie",
                iconId = R.drawable.shuffle_24px,
                contentDescription = "RandomMovie",
                onClick = { navigate(navController, Routes.RandomMovie) }
            )
        )
    }

    var userProfile by rememberSaveable {
        mutableStateOf(
            UserProfile(
                name = "Phuc Thinh",
                surname = "Dinh",
                preferredGenres = listOf("Action", "Comedy")
            )
        )
    }

    NavHost(
        navController = navController,
        startDestination = Routes.Splashscreen
    ) {
        composable<Routes.Splashscreen>() {
            Splashscreen(onNavigate = {
                navController.navigate(Routes.MovieList) {
                    popUpTo(Routes.Splashscreen) { inclusive = true }
                }
            })
        }

        composable<Routes.MovieList>() {
            val currentRoute = currentEntry?.destination?.route
            MovieListScreen(
                bottomItems,
                currentRoute,
                onItemClick = {
                    navController.navigate(Routes.MovieEditor(it))
                }
            )
        }

        composable<Routes.MovieEditor>() {
            MovieEditorScreen(
                onSave = {
                    navController.popBackStack() },
                onCancel = {
                    navController.popBackStack() }
            )
        }

        composable<Routes.RandomMovie>() {
            val currentRoute = currentEntry?.destination?.route
            RandomMovieScreen(
                bottomItems,
                currentRoute
            )
        }

        composable<Routes.UserProfile>() {
            val currentRoute = currentEntry?.destination?.route
            UserProfileScreen(
                bottomItems,
                currentRoute,
                userProfile,
                {
                    navController.navigate(Routes.UserProfileEditor(
                        userProfile.name,
                        userProfile.surname,
                        userProfile.preferredGenres
                    ))
                }
            )
        }

        composable<Routes.UserProfileEditor>() {
            UserProfileEditorScreen(
                saveUserProfile = {
                    userProfile = it
                    navController.popBackStack()
                },
                cancelEditing = {
                    navController.popBackStack()
                }
            )
        }
    }
}

fun navigate(navController: NavHostController, route: Routes) {
    navController.navigate(route) {
        popUpTo(navController.graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
