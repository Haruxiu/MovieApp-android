package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import cvut.fel.zan.movieapp.data.local.Movie
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.asStateFlow
import cvut.fel.zan.movieapp.data.local.mockMovies


class MovieListViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()


    init {
        viewModelScope.launch {
            movieRepository.getAllMovies()
                .collect { movieList ->
                    _movies.value = movieList
                }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        //loadLocalMovies()

        observeLocalMovies()
        loadMoviesFromApi()
    }

    private fun loadLocalMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = movieRepository.fetchMovies()) {
                is ApiCallResult.Success -> {
                    _movies.value = result.data
                }
                is ApiCallResult.Error -> {
                    _errorMessage.value = result.exception.message ?: "Neznámá chyba"
                }

                ApiCallResult.Loading -> {
                    _isLoading.value = true
                }
            }
            _isLoading.value = false
        }
    }

    private fun observeLocalMovies() {
        viewModelScope.launch {
            movieRepository.getAllMovies()
                .collect { movieList ->
                    _movies.value = movieList
                }
        }
    }

    private fun loadMoviesFromApi() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            when (val result = movieRepository.fetchAndStorePopularMovies()) {
                is ApiCallResult.Success -> {
                    // Movies are already inserted into the DB; no need to set _movies here.
                }
                is ApiCallResult.Error -> {
                    _errorMessage.value = result.exception.message ?: "Neznámá chyba"
                }
                ApiCallResult.Loading -> {
                    _isLoading.value = true
                }
            }

            _isLoading.value = false
        }
    }


    fun refresh() {
        //loadLoaclMovies()
        loadMoviesFromApi()
    }

    // Filter movies based on the search text
    fun getFilteredMovies(): List<Movie> {
        val searchQuery = _searchText.value.lowercase()
        return _movies.value.filter {
            it.title.lowercase().contains(searchQuery) || it.genre.lowercase().contains(searchQuery)
        }
    }

    fun updateSearchText(query: String) {
        _searchText.value = query
    }

    fun insertMovie(movie: Movie) {
        viewModelScope.launch {
            movieRepository.insertMovie(movie)
        }
    }


    fun downloadMockMovies() {
        viewModelScope.launch {
            movieRepository.insertMovies(mockMovies)
        }
    }

    fun deleteMovieById(id: Long) {
        viewModelScope.launch {
            movieRepository.deleteMovieById(id)
        }
    }

    fun deleteAllMovies() {
        viewModelScope.launch {
            movieRepository.deleteAllMovies()
        }
    }
}
