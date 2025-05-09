package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.local.Movie
import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import cvut.fel.zan.movieapp.ui.viewmodels.SharedUserProfileViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.MovieEditorViewModel

val viewModelModule = module {
    viewModel { MovieListViewModel(get<MovieRepository>()) }
    viewModel { SharedUserProfileViewModel() }
    viewModel { (initialMovie: Movie?) -> MovieEditorViewModel(get(), initialMovie) }
}
