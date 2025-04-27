package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomMovieScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: MovieListViewModel = getViewModel()
) {
    val movieList by viewModel.movies.collectAsStateWithLifecycle()
    var randomMovie by remember { mutableStateOf<Movie?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Random Movie Picker") }
            )
        },
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (randomMovie != null) {
                    RandomMovieContent(movie = randomMovie!!)
                    Spacer(modifier = Modifier.height(32.dp))
                }

                Button(
                    onClick = {
                        if (movieList.isNotEmpty()) {
                            randomMovie = movieList.random()
                        } else {
                            randomMovie = null
                        }
                    }
                ) {
                    Text("Pick a Random Movie 🎲")
                }

                if (movieList.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No movies available. Please add some movies first.")
                }
            }
        }
    }
}

@Composable
fun RandomMovieContent(movie: Movie) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val imageModifier = Modifier
            .width(150.dp)
            .height(225.dp)

        if (movie.posterUrl.isNotEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(movie.posterUrl)
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(R.drawable.placeholder_poster),
                error = painterResource(R.drawable.placeholder_poster),
                contentDescription = movie.title,
                modifier = imageModifier
            )
        } else {
            Image(
                painter = painterResource(R.drawable.placeholder_poster),
                contentDescription = "No poster available",
                modifier = imageModifier
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(movie.title, style = MaterialTheme.typography.titleLarge)
        Text("${movie.genre} • ${movie.releaseYear}", style = MaterialTheme.typography.bodyMedium)
        Text("${movie.rating}⭐", style = MaterialTheme.typography.bodyMedium)
    }
}
