package cvut.fel.zan.movieapp.ui.navigation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.local.UserPreferencesKeys
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.data.local.dataStore
import cvut.fel.zan.movieapp.ui.screens.*
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.getViewModel
import org.koin.core.parameter.parametersOf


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

    val currentBackStackEntry = navController.currentBackStackEntryAsState()

    val bottomItems = remember {
        listOf(
            BottomNavigationItem(
                route = Routes.MovieList::class.qualifiedName.toString(),
                label = "Movies",
                iconId = R.drawable.travel_explore_24px,
                contentDescription = "Movies",
                onClick = { navigate(navController, Routes.MovieList) }
            ),
            BottomNavigationItem(
                route = Routes.UserProfile::class.qualifiedName.toString(),
                label = "Profile",
                iconId = R.drawable.person_24px,
                contentDescription = "Profile",
                onClick = { navigate(navController, Routes.UserProfile) }
            ),
            BottomNavigationItem(
                route = Routes.WatchedMovies::class.qualifiedName.toString(),
                label = "WatchedMovies",
                iconId = R.drawable.bookmarks_24px,
                contentDescription = "WatchedMovies",
                onClick = { navigate(navController, Routes.WatchedMovies) }
            )
        )
    }

    val context = LocalContext.current
    val dataStore = context.dataStore

    var userProfile by rememberSaveable {
        mutableStateOf(UserProfile(
            name = "Phuc Thinh",
            surname = "Dinh"
        ))
    }

    LaunchedEffect(Unit) {
        dataStore.data.first().let { prefs ->
            userProfile = UserProfile(
                name = prefs[UserPreferencesKeys.NAME] ?: userProfile.name,
                surname = prefs[UserPreferencesKeys.SURNAME] ?: userProfile.surname,
                avatarUri = prefs[UserPreferencesKeys.AVATAR_URI]
            )
        }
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
            MovieHomeScreen(
                navController,
                bottomItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }

        composable(
            route = "MovieDetails/{$MOVIE_ID_ARG}",
            arguments = listOf(navArgument(MOVIE_ID_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString(MOVIE_ID_ARG) ?: "1"
            Log.e("TAG_PASSED_KEY", "MovieDetails movieId = $movieId")
            MovieDetailsScreen(
                navController,
                movieId,
                bottomItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }

        composable(
            route = "SeeAll/{$SeeAllTags}",
            arguments = listOf(navArgument(SeeAllTags) { type = NavType.StringType })
        ) { backStackEntry ->
            val tag = backStackEntry.arguments?.getString(SeeAllTags) ?: "1"
            Log.e("TAG_PASSED_KEY_all", "SeeAll tag = $tag")
            SeeAllScreen(
                tag,
                navController,
                bottomItems,
                currentBackStackEntry.value?.destination?.route,
            )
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

        composable<Routes.MovieSearch>() {
            SearchScreen(
                navController,
                bottomItems,
                currentBackStackEntry.value?.destination?.route
            )
        }

        composable<Routes.WatchedMovies>() {
            WatchedMoviesScreen(
                navController,
                bottomItems,
                currentBackStackEntry.value?.destination?.route
            )
        }

        composable<Routes.UserProfile>() { backstack ->
            UserProfileScreen(
                bottomItems,
                currentBackStackEntry.value?.destination?.route,
                userProfile,
                startEditing = {
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("initialProfile", userProfile)
                    navController.navigate(Routes.UserProfileEditor(
                        userProfile.name,
                        userProfile.surname,
                        userProfile.avatarUri
                    ))
                },
                onClickBack = {
                    navController.popBackStack()
                }
            )

            // Watch for updates from the editor
            LaunchedEffect(Unit) {
                backstack.savedStateHandle.getStateFlow<UserProfile>(
                    "updatedProfile",
                    userProfile
                ).collect { updated ->
                    if (updated != userProfile) {
                        userProfile = updated
                    }
                }
            }
        }

        composable<Routes.UserProfileEditor>(){ backStack ->
            // pull the profile from the handle
            val initial = backStack.savedStateHandle
                .getStateFlow("initialProfile", UserProfile()).value

            val context = LocalContext.current
            val dataStore = context.dataStore

            val route = try {
                backStack.toRoute<Routes.UserProfileEditor>()
            } catch (e: Exception) {
                Routes.UserProfileEditor(
                    name = initial.name,
                    surname = initial.surname,
                    avatarUri = initial.avatarUri
                )
            }

            val vm: UserProfileEditorViewModel = getViewModel(
                parameters = {
                    parametersOf(
                        backStack.savedStateHandle,
                        dataStore,
                        UserProfile(
                            name = route.name,
                            surname = route.surname,
                            avatarUri = route.avatarUri
                        )
                    )
                }
            )
            val previousEntry = navController.previousBackStackEntry

            UserProfileEditorScreen(
                saveUserProfile = { updatedProfile ->
                    previousEntry?.savedStateHandle?.set("updatedProfile", updatedProfile)
                    navController.popBackStack()
                },
                cancelEditing = { navController.popBackStack() },
                viewModel = vm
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