package cvut.fel.zan.movieapp.di


import androidx.lifecycle.SavedStateHandle
import cvut.fel.zan.movieapp.ui.viewmodels.MovieDetailsViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.SearchViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import org.koin.dsl.module


val viewModelModule = module {
    factory { MovieListViewModel(movieRepository = get()) }
    factory { MovieDetailsViewModel(repository = get()) }
    factory { SearchViewModel(searchRepository = get()) }
    factory { WatchedMoviesViewModel(myMovieListRepository = get()) }
    factory { (handle: SavedStateHandle) -> UserProfileEditorViewModel(savedStateHandle = handle) }

}
