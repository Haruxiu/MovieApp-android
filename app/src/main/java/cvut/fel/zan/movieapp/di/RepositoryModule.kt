package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.repository.MovieDetailsRepository
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import cvut.fel.zan.movieapp.data.repository.MyMovieListRepository
import cvut.fel.zan.movieapp.data.repository.SearchRepository
import org.koin.dsl.module

val repositoryModule = module {
    single { MyMovieListRepository(movieDao = get()) }
    single { MovieRepository(apiService = get()) }
    single { MovieDetailsRepository(apiService = get()) }
    single { SearchRepository(apiService = get()) }
}
