package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import cvut.fel.zan.movieapp.data.repository.MyMovieListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch

enum class SortOrder {
    RATING_HIGH_TO_LOW,
    RATING_LOW_TO_HIGH,
    DATE_NEWEST_TO_OLDEST,
    DATE_OLDEST_TO_NEWEST,
    TITLE_A_TO_Z,
    TITLE_Z_TO_A
}

class WatchedMoviesViewModel(
    private val myMovieListRepository: MyMovieListRepository
): ViewModel() {
    private var _exist = mutableStateOf(0)
    val exist: State<Int> = _exist

    private val _myMovieData = mutableStateOf<Flow<List<MyMoviesModel>>>(emptyFlow())
    val myMovieData: State<Flow<List<MyMoviesModel>>> = _myMovieData

    private val _sortOrder = mutableStateOf<SortOrder?>(null)
    val sortOrder: State<SortOrder?> = _sortOrder

    init {
        allMovieData()
    }

    private fun allMovieData() {
        _myMovieData.value = myMovieListRepository.getAllData()
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        applySorting()
    }

    private fun applySorting() {
        _myMovieData.value = myMovieListRepository.getAllData().map { movies ->
            when (_sortOrder.value) {
                SortOrder.RATING_HIGH_TO_LOW -> movies.sortedByDescending { it.myRating }
                SortOrder.RATING_LOW_TO_HIGH -> movies.sortedBy { it.myRating }
                SortOrder.DATE_NEWEST_TO_OLDEST -> movies.sortedByDescending { it.releaseDate }
                SortOrder.DATE_OLDEST_TO_NEWEST -> movies.sortedBy { it.releaseDate }
                SortOrder.TITLE_A_TO_Z -> movies.sortedBy { it.title }
                SortOrder.TITLE_Z_TO_A -> movies.sortedByDescending { it.title }
                null -> movies
            }
        }
    }

    fun exist(id: Int) {
        viewModelScope.launch {
            _exist.value = myMovieListRepository.exist(id = id)
        }
    }

    // In WatchedMoviesViewModel.kt
    @androidx.annotation.RequiresPermission(android.Manifest.permission.SCHEDULE_EXACT_ALARM)
    fun addToMyList(movie: MyMoviesModel) {
        viewModelScope.launch {
            try {
                myMovieListRepository.insertMovieInList(movie)
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }.invokeOnCompletion {
            exist(movie.id)
        }
    }

    fun removeFromMyList(id: Int) {
        viewModelScope.launch {
            myMovieListRepository.removeFromList(id = id)
        }.invokeOnCompletion {
            exist(id = id)
        }
    }

}