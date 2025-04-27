package cvut.fel.zan.movieapp.di

import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.data.repository.MovieRepository


val viewModelModule = module {
    viewModel {MovieListViewModel(get<MovieRepository>()) }
}
