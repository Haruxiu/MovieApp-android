package cvut.fel.zan.movieapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_movies_table")
data class MyMoviesModel(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val imagePath: String?,
    val title: String,
    val releaseDate: String,
    val rating: Double,
    val addedOn: String,
    val myRating: Double? = null,
    val genreNames: List<String>
)
