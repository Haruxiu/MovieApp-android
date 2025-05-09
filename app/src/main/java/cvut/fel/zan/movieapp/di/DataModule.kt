package cvut.fel.zan.movieapp.di


import cvut.fel.zan.movieapp.data.datasource.MovieDbDataSource
import cvut.fel.zan.movieapp.data.datasource.MovieRemoteDatasource
import cvut.fel.zan.movieapp.data.db.MovieDatabase
import cvut.fel.zan.movieapp.data.repository.MovieRepository

import org.koin.dsl.module

val dataModule = module {
    single { MovieDbDataSource(get()) }
    single { MovieRemoteDatasource(get()) }
    single { MovieRepository(get(), get()) }
}
