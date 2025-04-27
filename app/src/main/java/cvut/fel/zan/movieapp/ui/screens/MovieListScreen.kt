package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import cvut.fel.zan.movieapp.ui.components.AddMovieDialog
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    onItemClick: (Long) -> Unit,
    viewModel: MovieListViewModel = getViewModel()
) {
    val movieList by viewModel.movies.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var isSelectionMode by remember { mutableStateOf(false) }
    val selectedMovieIds = remember { mutableStateListOf<Long>() }

    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showDeleteAllConfirmation by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddMovieDialog(
            onDismissRequest = { showAddDialog = false },
            onMovieAdded = { movie ->
                viewModel.insertMovie(movie)
                showAddDialog = false
            }
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to delete the selected movies?") },
            confirmButton = {
                TextButton(onClick = {
                    selectedMovieIds.forEach { id ->
                        viewModel.deleteMovieById(id)
                    }
                    selectedMovieIds.clear()
                    isSelectionMode = false
                    showDeleteConfirmation = false
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteAllConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirmation = false },
            title = { Text("Confirm Delete All") },
            text = { Text("This will delete all movies. Are you sure?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAllMovies()
                    selectedMovieIds.clear()
                    isSelectionMode = false
                    showDeleteAllConfirmation = false
                }) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Movies") },
                actions = {
                    IconButton(onClick = { viewModel.downloadMockMovies() }) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Download")
                    }
                    IconButton(
                        onClick = {
                            if (!isSelectionMode) {
                                isSelectionMode = true
                            } else {
                                if (selectedMovieIds.isNotEmpty()) {
                                    showDeleteConfirmation = true
                                } else {
                                    showDeleteAllConfirmation = true
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = if (isSelectionMode) "Confirm delete" else "Enter delete mode"
                        )
                    }
                }
            )
        },
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentDestination) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add new movie")
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    MovieListContent(
                        movieList = movieList,
                        selectedMovieIds = selectedMovieIds.toSet(),
                        isSelectionMode = isSelectionMode,
                        onMovieCheckedChange = { movieId, isChecked ->
                            if (isChecked) {
                                selectedMovieIds.add(movieId)
                            } else {
                                selectedMovieIds.remove(movieId)
                            }
                        },
                        onClick = { movieId ->
                            if (!isSelectionMode) {
                                onItemClick(movieId)
                            } else {
                                if (selectedMovieIds.contains(movieId)) {
                                    selectedMovieIds.remove(movieId)
                                } else {
                                    selectedMovieIds.add(movieId)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun MovieListContent(
    movieList: List<Movie>,
    selectedMovieIds: Set<Long>,
    isSelectionMode: Boolean,
    onMovieCheckedChange: (Long, Boolean) -> Unit,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(movieList) { movie ->
            MovieItem(
                movie = movie,
                isSelected = selectedMovieIds.contains(movie.id),
                isSelectionMode = isSelectionMode,
                onCheckedChange = { isChecked ->
                    onMovieCheckedChange(movie.id, isChecked)
                },
                onClick = onClick
            )
        }
    }
}

@Composable
fun MovieItem(
    movie: Movie,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(movie.id) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelectionMode) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onCheckedChange
            )
        }

        val imageModifier = Modifier
            .width(80.dp)
            .height(120.dp)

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

        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(movie.title, style = MaterialTheme.typography.titleMedium)
            Text(movie.genre, style = MaterialTheme.typography.bodyMedium)
            Text("${movie.releaseYear} • ${movie.rating}⭐", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
