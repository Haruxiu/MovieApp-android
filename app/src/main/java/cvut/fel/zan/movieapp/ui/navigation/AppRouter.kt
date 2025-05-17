package cvut.fel.zan.movieapp.ui.navigation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.screens.*


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun AppRouter() {
    val navController = rememberNavController()

    MainAppRouter(
        navController = navController
        )
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun MainAppRouter(navController: NavHostController) {
    val MOVIE_ID_ARG = "movieId"
    val SeeAllTags = "seeAllTags"
    val genreId = "genId"
    val genreName = "genName"

    val bottomItems = remember {
        listOf(
            BottomNavigationItem(
                route = Routes.MovieList.route,
                label = "Movies",
                iconId = R.drawable.travel_explore_24px,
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
                route = Routes.WatchedMovies.route,
                label = "WatchedMovies",
                iconId = R.drawable.bookmarks_24px,
                contentDescription = "WatchedMovies",
                onClick = { navigate(navController, Routes.WatchedMovies) }
            )
        )
    }

    var userProfile by rememberSaveable {
        mutableStateOf(UserProfile(name = "Phuc Thinh", surname = "Dinh"))
    }

    NavHost(
        navController = navController,
        startDestination = Routes.Splashscreen.route
    ) {
        composable(Routes.Splashscreen.route) {
            Splashscreen(onNavigate = {
                navController.navigate(Routes.MovieList.route) {
                    popUpTo(Routes.Splashscreen.route) { inclusive = true }
                }
            })
        }

        composable(Routes.MovieList.route) {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            MovieHomeScreen(navController, bottomItems, currentRoute)
        }

        composable(
            route = "MovieDetails/{$MOVIE_ID_ARG}",
            arguments = listOf(navArgument(MOVIE_ID_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString(MOVIE_ID_ARG) ?: "1"
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            Log.e("TAG_PASSED_KEY", "MovieDetails movieId = $movieId")
            MovieDetailsScreen(navController, movieId, bottomItems, currentRoute)
        }

        composable(
            route = "SeeAll/{$SeeAllTags}",
            arguments = listOf(navArgument(SeeAllTags) { type = NavType.StringType })
        ) { backStackEntry ->
            val tag = backStackEntry.arguments?.getString(SeeAllTags) ?: "1"
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            Log.e("TAG_PASSED_KEY_all", "SeeAll tag = $tag")
            SeeAllScreen(tag, navController, bottomItems, currentRoute)
        }

        composable(
            route = "GenreWise/{$genreId}/{$genreName}",
            arguments = listOf(
                navArgument(genreId) { type = NavType.StringType },
                navArgument(genreName) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(genreId) ?: "1"
            val name = backStackEntry.arguments?.getString(genreName) ?: ""
            GenreWiseMoviesScreen(id, name, navController)
        }

        composable(Routes.MovieSearch.route) {
            SearchScreen(navController = navController)
        }

        composable(Routes.WatchedMovies.route) {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            WatchedMoviesScreen(navController, bottomItems, currentRoute)
        }

        composable<Routes.UserProfile>() {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            UserProfileScreen(
                bottomItems,
                currentRoute,
                userProfile,
                {
                    navController.navigate(
                        Routes.UserProfileEditor(
                            userProfile.name,
                            userProfile.surname,
                        )
                    )
                },
                onClickBack = {
                    navController.popBackStack()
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
