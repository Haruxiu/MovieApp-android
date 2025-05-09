package cvut.fel.zan.movieapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.ui.components.FullScreenDialogTopBar
import cvut.fel.zan.movieapp.ui.viewmodels.MovieEditorEvent
import cvut.fel.zan.movieapp.ui.viewmodels.MovieEditorViewModel
import org.koin.androidx.compose.getViewModel


@Composable
fun MovieEditorScreen(
    onSave: () -> Unit,
    onCancel: () -> Unit,
    initialMovie: Movie? = null
) {
    val viewModel: MovieEditorViewModel = getViewModel()
    val state = viewModel.movie.collectAsState().value

    Scaffold(
        topBar = {
            FullScreenDialogTopBar(
                title = "Edit Movie",
                cancelEditing = onCancel,
                saveUserProfile = {
                    viewModel.saveMovie(onSave)
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        MovieEditorContent(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(padding)
        )
    }
}



@Composable
fun MovieEditorContent(
    state: cvut.fel.zan.movieapp.ui.viewmodels.MovieEditorUiState,
    onEvent: (MovieEditorEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val fieldModifier = Modifier
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .fillMaxWidth()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        MovieEditorTextField("Title", state.title, { onEvent(MovieEditorEvent.TitleChanged(it)) }, fieldModifier)
        MovieEditorTextField("Director", state.director, { onEvent(MovieEditorEvent.DirectorChanged(it)) }, fieldModifier)
        MovieEditorTextField("Release Year", state.releaseYear, { onEvent(MovieEditorEvent.ReleaseYearChanged(it)) }, fieldModifier)
        MovieEditorTextField("Genre", state.genre, { onEvent(MovieEditorEvent.GenreChanged(it)) }, fieldModifier)
        MovieEditorTextField("Rating", state.rating, { onEvent(MovieEditorEvent.RatingChanged(it)) }, fieldModifier)
        MovieEditorTextField("Poster URL", state.posterUrl, { onEvent(MovieEditorEvent.PosterUrlChanged(it)) }, fieldModifier)
    }
}

@Composable
fun MovieEditorTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        modifier = modifier
    )
}
