package cvut.fel.zan.movieapp.di

import cvut.fel.zan.movieapp.data.repository.MovieDetailsRepository
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import cvut.fel.zan.movieapp.data.repository.MyMovieListRepository
import cvut.fel.zan.movieapp.data.repository.SearchRepository
import cvut.fel.zan.movieapp.data.repository.UserProfileRepository
import org.koin.dsl.module

val repositoryModule = module {
    single { MyMovieListRepository(get(), get()) }
    single { MovieRepository(apiService = get()) }
    single { MovieDetailsRepository(apiService = get()) }
    single { SearchRepository(apiService = get()) }
    single { UserProfileRepository(get()) }
}
