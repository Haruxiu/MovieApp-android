package cvut.fel.zan.movieapp.di

import android.app.Application
import androidx.room.Room
import cvut.fel.zan.movieapp.data.db.MovieDatabase
import cvut.fel.zan.movieapp.data.datasource.MovieDbDataSource
import cvut.fel.zan.movieapp.data.datasource.MovieRemoteDatasource
import cvut.fel.zan.movieapp.data.remote.MoviesWebApi
import cvut.fel.zan.movieapp.data.repository.MovieRepository
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.SharedUserProfileViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {
    // Room Database
    single {
        Room.databaseBuilder(
            androidContext(),
            MovieDatabase::class.java,
            "movie_database"
        )
            .fallbackToDestructiveMigration(false)
            .build()
    }

    // DAO
    single { get<MovieDatabase>().movieDao() }

    // Local DataSource
    single { MovieDbDataSource(get()) }

    // Retrofit instance
    single {
        Retrofit.Builder()
            .baseUrl("https://example.com/api/") // TODO: Replace with your real base URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Web API
    single { get<Retrofit>().create(MoviesWebApi::class.java) }

    // Remote DataSource
    single { MovieRemoteDatasource(get()) }

    // Repository
    single { MovieRepository(get(), get()) }

    // ViewModels
    viewModel { MovieListViewModel(get()) }
    viewModel { SharedUserProfileViewModel() }
}
