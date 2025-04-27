package cvut.fel.zan.movieapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val director: String = "",
    val releaseYear: Int = 0,
    val genre: String = "",
    val rating: Float = 0.0f,
    val posterUrl: String = ""
)