package cvut.fel.zan.movieapp.di

import androidx.room.Room
import cvut.fel.zan.movieapp.data.db.MovieDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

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
}
