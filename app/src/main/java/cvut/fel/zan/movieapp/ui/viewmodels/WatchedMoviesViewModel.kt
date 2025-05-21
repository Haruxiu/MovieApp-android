package cvut.fel.zan.movieapp.ui.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import cvut.fel.zan.movieapp.data.repository.MyMovieListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

class WatchedMoviesViewModel(
    private val myMovieListRepository: MyMovieListRepository
): ViewModel() {
    private var _exist = mutableStateOf(0)
    val exist: State<Int> = _exist

    private val _myMovieData = mutableStateOf<Flow<List<MyMoviesModel>>>(emptyFlow())
    val myMovieData: State<Flow<List<MyMoviesModel>>> = _myMovieData

    init {
        allMovieData()
    }

    private fun allMovieData() {
        _myMovieData.value = myMovieListRepository.getAllData()
    }

    fun exist(id: Int) {
        viewModelScope.launch {
            _exist.value = myMovieListRepository.exist(id = id)
        }
    }

    @androidx.annotation.RequiresPermission(android.Manifest.permission.SCHEDULE_EXACT_ALARM)
    fun addToMyList(movie: MyMoviesModel) {
        viewModelScope.launch  {
            myMovieListRepository.insertMovieInList(movie)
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