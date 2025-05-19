package cvut.fel.zan.movieapp.di

import androidx.room.Room
import cvut.fel.zan.movieapp.data.db.MovieDao
import cvut.fel.zan.movieapp.data.db.MovieDatabase
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val databaseModule = module {
    single<MovieDatabase> {
        Room.databaseBuilder(
                androidApplication(),
                MovieDatabase::class.java,
                "watch_list_table"
            ).fallbackToDestructiveMigration(false)
            .build()
    }

    single<MovieDao> { get<MovieDatabase>().movieDao() }
}
