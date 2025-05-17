package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fel.zan.movieapp.data.remote.response.MovieDetailsDTO
import cvut.fel.zan.movieapp.data.remote.response.MovieResponse
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import cvut.fel.zan.movieapp.data.repository.MovieDetailsRepository
import cvut.fel.zan.movieapp.models.Cast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    private val repository: MovieDetailsRepository
) : ViewModel() {
    private val _response: MutableStateFlow<ApiCallResult<MovieDetailsDTO?>> =
        MutableStateFlow(ApiCallResult.Loading)
    val detailsMovieResponses: StateFlow<ApiCallResult<MovieDetailsDTO?>> = _response


    private val _response2: MutableStateFlow<ApiCallResult<MovieResponse?>> =
        MutableStateFlow(ApiCallResult.Loading)
    val similarMovieResponses: StateFlow<ApiCallResult<MovieResponse?>> = _response2

    private val _response3: MutableStateFlow<ApiCallResult<List<Cast>?>> =
        MutableStateFlow(ApiCallResult.Loading)
    val castMovieResponses: StateFlow<ApiCallResult<List<Cast>?>> = _response3


    fun fetchMoviesDetails(movieId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getMoviesDetailsRepo(movieId).first()
                _response.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

    fun fetchSimilarMovies(movieId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getSimilarMoviesRepo(movieId).first()
                _response2.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response2.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

    fun fetchCasteOfMovies(movieId: String) {
        viewModelScope.launch {
            try {
                val response = repository.getCastMoviesRepo(movieId).first()

                val castList = response.castResult ?: emptyList()
                _response3.emit(ApiCallResult.Success(castList)) // Emit list of cast in Success state

            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response3.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

}
