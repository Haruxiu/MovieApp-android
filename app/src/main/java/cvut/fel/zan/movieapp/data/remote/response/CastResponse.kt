package cvut.fel.zan.movieapp.data.remote.response

import com.google.gson.annotations.SerializedName
import cvut.fel.zan.movieapp.models.Cast

data class CastResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("cast")
    val castResult: List<Cast>
)
