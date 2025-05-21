package cvut.fel.zan.movieapp.data.remote.response

import com.google.gson.annotations.SerializedName
import cvut.fel.zan.movieapp.models.Genre

data class GenreResponse(
    @SerializedName("genres")
    val genres: List<Genre>,
    @SerializedName("id")
    val id: Int?,
    @SerializedName("name")
    val name: String
)
