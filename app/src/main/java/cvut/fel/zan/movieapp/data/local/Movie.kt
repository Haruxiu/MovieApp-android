package cvut.fel.zan.movieapp.data.local

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


@Parcelize
@Serializable
data class Movie(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val imagePath: String?,
    val title: String,
    val releaseDate: String,
    val rating: Double,
    val addedOn: String,
    val myRating: Double? = null
) : Parcelable
