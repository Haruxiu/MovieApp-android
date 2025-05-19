package cvut.fel.zan.movieapp.utils

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import cvut.fel.zan.movieapp.data.remote.response.MovieDetailsDTO
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split(",")
}

@RequiresApi(Build.VERSION_CODES.O)
fun MovieDetailsDTO.toMyMoviesModel(userRating: Double?): MyMoviesModel {
    return MyMoviesModel(
        id = 0,
        title = title,
        imagePath = posterPath,
        releaseDate = releaseDate,
        rating = voteAverage,
        addedOn = getCurrentFormattedDateTime(),
        myRating = userRating,
        genreNames = genres.map { it.name },
    )
}

@RequiresApi(Build.VERSION_CODES.O)
private fun getCurrentFormattedDateTime(): String {
    val current = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    return current.format(formatter)
}