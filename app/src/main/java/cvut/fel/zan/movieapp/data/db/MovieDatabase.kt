package cvut.fel.zan.movieapp.data.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cvut.fel.zan.movieapp.utils.Converters

@AutoMigration(from = 2, to = 3)
@Database(version = 3, entities = [MyMoviesModel::class], exportSchema = false)
@TypeConverters(Converters::class)
abstract class MovieDatabase():RoomDatabase() {
    abstract fun movieDao(): MovieDao
}