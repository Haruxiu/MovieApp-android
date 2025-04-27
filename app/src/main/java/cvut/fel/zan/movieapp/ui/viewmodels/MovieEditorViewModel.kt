package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

data class MovieEditorUiState(
    val id: Long? = null,
    val title: String = "",
    val director: String = "",
    val releaseYear: String = "",
    val genre: String = "",
    val rating: String = "",
    val posterUrl: String = ""
)

sealed class MovieEditorEvent {
    data class TitleChanged(val newTitle: String) : MovieEditorEvent()
    data class DirectorChanged(val newDirector: String) : MovieEditorEvent()
    data class ReleaseYearChanged(val newYear: String) : MovieEditorEvent()
    data class GenreChanged(val newGenre: String) : MovieEditorEvent()
    data class RatingChanged(val newRating: String) : MovieEditorEvent()
    data class PosterUrlChanged(val newUrl: String) : MovieEditorEvent()
}

class MovieEditorViewModel(
    private val repository: MovieRepository,
    initialMovie: Movie? = null
) : ViewModel() {

    private val _movie = MutableStateFlow(
        initialMovie?.toUiState() ?: MovieEditorUiState()
    )
    val movie = _movie.asStateFlow()

    fun onEvent(event: MovieEditorEvent) {
        _movie.update { current ->
            when (event) {
                is MovieEditorEvent.TitleChanged -> current.copy(title = event.newTitle)
                is MovieEditorEvent.DirectorChanged -> current.copy(director = event.newDirector)
                is MovieEditorEvent.ReleaseYearChanged -> current.copy(releaseYear = event.newYear)
                is MovieEditorEvent.GenreChanged -> current.copy(genre = event.newGenre)
                is MovieEditorEvent.RatingChanged -> current.copy(rating = event.newRating)
                is MovieEditorEvent.PosterUrlChanged -> current.copy(posterUrl = event.newUrl)
            }
        }
    }

    fun saveMovie(onSaved: () -> Unit = {}) {
        val ui = _movie.value
        val movie = Movie(
            id = ui.id?.toLong() ?: 0L,
            title = ui.title,
            director = ui.director,
            releaseYear = ui.releaseYear.toIntOrNull() ?: 0,
            genre = ui.genre,
            rating = ui.rating.toFloatOrNull() ?: 0f,
            posterUrl = ui.posterUrl
        )

        viewModelScope.launch {
            if (ui.id == null) {
                repository.insertMovie(movie)
            } else {
                repository.updateMovie(movie)
            }
            onSaved()
        }
    }

}

private fun Movie.toUiState(): MovieEditorUiState = MovieEditorUiState(
    id = id,
    title = title,
    director = director,
    releaseYear = releaseYear.toString(),
    genre = genre,
    rating = rating.toString(),
    posterUrl = posterUrl
)
