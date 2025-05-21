package cvut.fel.zan.movieapp.di


import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.SavedStateHandle
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.ui.viewmodels.MovieDetailsViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.SearchViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileEditorViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {
    factory { MovieListViewModel(movieRepository = get()) }
    factory { MovieDetailsViewModel(repository = get()) }
    factory { SearchViewModel(searchRepository = get()) }
    factory { WatchedMoviesViewModel(myMovieListRepository = get()) }
    factory { UserProfileViewModel(repository = get()) }

    viewModel { (savedStateHandle: SavedStateHandle, dataStore: DataStore<Preferences>, initial: UserProfile) ->
        UserProfileEditorViewModel(savedStateHandle, dataStore, initial)
    }
}
