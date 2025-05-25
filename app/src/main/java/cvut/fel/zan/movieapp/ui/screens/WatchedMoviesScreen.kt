package cvut.fel.zan.movieapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.ui.components.DismissBackground
import cvut.fel.zan.movieapp.ui.components.FilterMenu
import cvut.fel.zan.movieapp.ui.components.SearchMovieCard
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.navigation.Routes
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import cvut.fel.zan.movieapp.utils.CenteredTopBar
import cvut.fel.zan.movieapp.utils.Constants.Companion.BASE_POSTER_IMAGE_URL
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WatchedMoviesScreen(
    navController: NavHostController,
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
) {
    val watchedMoviesViewModel: WatchedMoviesViewModel = getViewModel()
    val roomData = watchedMoviesViewModel.myMovieData.value.collectAsState(initial = emptyList()).value
    val existValue = watchedMoviesViewModel.exist.value
    val currentSortOrder = watchedMoviesViewModel.sortOrder.value

    Scaffold(
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        topBar = {
            Column {
                CenteredTopBar(
                    "MyList (${roomData.size})",
                    { navController.navigate(Routes.MovieSearch) },
                    { navController.popBackStack() }
                )
                FilterMenu(
                    currentSortOrder = currentSortOrder,
                    onSortOrderSelected = { order ->
                        watchedMoviesViewModel.setSortOrder(order)
                    }
                )
            }
        }
    ) { padding: PaddingValues ->
        if (roomData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.sentiment_neutral_24px),
                    contentDescription = "No data"
                )
                Text(
                    text = "No Data in MyList",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(roomData, key = { it.id }) {
                    val movie = it
                    val imageUrl = movie.imagePath?.let { BASE_POSTER_IMAGE_URL + it }
                    val context = LocalContext.current
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = {
                            when (it) {
                                SwipeToDismissBoxValue.EndToStart -> {
                                    watchedMoviesViewModel.removeFromMyList(movie.id)
                                    Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT)
                                        .show()
                                }
                                SwipeToDismissBoxValue.Settled -> {
                                    return@rememberSwipeToDismissBoxState false
                                }
                                SwipeToDismissBoxValue.StartToEnd -> {
                                }
                            }
                            return@rememberSwipeToDismissBoxState true
                        },
                        positionalThreshold = { it * .25f }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = { DismissBackground(dismissState) },
                        content = {
                            SearchMovieCard(
                                imageUrl = imageUrl ?: "",
                                title = movie.title,
                                overview = movie.releaseDate,
                                myRating = movie.myRating,
                                isInWatchedList = true,
                            ) {
                                navController.navigate(Routes.MovieDetails.route + "/${movie.id}")
                            }
                        }
                    )
                }
            }
        }
    }
}