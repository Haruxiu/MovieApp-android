package cvut.fel.zan.movieapp.ui.viewmodels

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import cvut.fel.zan.movieapp.data.remote.response.GenreResponse
import cvut.fel.zan.movieapp.data.remote.response.MovieResponse
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import cvut.fel.zan.movieapp.models.Movies
import cvut.fel.zan.movieapp.utils.NetworkUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first


class MovieListViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _response2: MutableStateFlow<ApiCallResult<MovieResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val discoveryMovieResponses: StateFlow<ApiCallResult<MovieResponse?>> = _response2

    private val _response3: MutableStateFlow<ApiCallResult<MovieResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val trendingMovieResponses: StateFlow<ApiCallResult<MovieResponse?>> = _response3

    private val _response4: MutableStateFlow<ApiCallResult<MovieResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val nowPlayingMoviesResponses: StateFlow<ApiCallResult<MovieResponse?>> = _response4

    private val _response5: MutableStateFlow<ApiCallResult<MovieResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val upcomingMoviesResponses: StateFlow<ApiCallResult<MovieResponse?>> = _response5

    private val _response6: MutableStateFlow<ApiCallResult<GenreResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val genresMoviesResponses: StateFlow<ApiCallResult<GenreResponse?>> = _response6

    private val _response7: MutableStateFlow<ApiCallResult<GenreResponse?>> = MutableStateFlow(ApiCallResult.Loading)
    val popularMoviesResponses: StateFlow<ApiCallResult<GenreResponse?>> = _response7

    var genresWiseMovieListState: Flow<PagingData<Movies>>? = null

    private val networkUtils = NetworkUtils()
    val networkType = networkUtils.networkType

    init {
        fetchDiscoverMovies()
        fetchTrendingMovies()
        fetchNowPlayingMovies()
        fetchUpcomingMovies()
        fetchGenreResponse()
    }

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    @RequiresApi(Build.VERSION_CODES.S)
    fun registerNetwork(context: Context) {
        networkUtils.registerNetworkCallback(context)
    }



    val nowPlayingAllListState = movieRepository.getAllMoviesPagination("nowPlayingAllListScreen").flow.cachedIn(viewModelScope)
    val popularAllListState = movieRepository.getAllMoviesPagination("popularAllListScreen").flow.cachedIn(viewModelScope)
    val discoverListState = movieRepository.getAllMoviesPagination("discoverListScreen").flow.cachedIn(viewModelScope)
    val upcomingListState = movieRepository.getAllMoviesPagination("upcomingListScreen").flow.cachedIn(viewModelScope)


    fun setGenreData(genreSelected: Int) {
        genresWiseMovieListState=  movieRepository.getGenresWiseMovieRepo(genreSelected).flow.cachedIn(viewModelScope)
    }


    fun fetchDiscoverMovies() {
        viewModelScope.launch {
            try {
                val response = movieRepository.getDiscoverMoviesRepo().first()
                _response2.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response2.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }
    fun fetchTrendingMovies() {
        viewModelScope.launch {
            try {
                val response = movieRepository.getTrendingMoviesRepo().first()
                _response3.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response3.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }


    fun fetchNowPlayingMovies() {
        viewModelScope.launch {
            try {
                val response = movieRepository.getNowPlayingMoviesRepo().first()
                _response4.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response4.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

//    fun fetchPopularMovies() {
//        viewModelScope.launch {
//            try {
//                val response = movieRepository.getPopularMoviesRepo().first()
//                _response7.emit(ApiCallResult.Success(response))
//            } catch (e: Exception) {
//                val errorMessage = "An error occurred. Please try again."
//                _response7.emit(ApiCallResult.Error(errorMessage))
//            }
//        }
//    }


    fun fetchUpcomingMovies() {
        viewModelScope.launch {
            try {
                val response = movieRepository.getUpcomingMoviesRepo().first()
                _response5.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response5.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

    fun fetchGenreResponse() {
        viewModelScope.launch {
            try {
                val response = movieRepository.getMovieGenresRepo().first()
                _response6.emit(ApiCallResult.Success(response))
            } catch (e: Exception) {
                val errorMessage = "An error occurred. Please try again."
                _response6.emit(ApiCallResult.Error(errorMessage))
            }
        }
    }

}
