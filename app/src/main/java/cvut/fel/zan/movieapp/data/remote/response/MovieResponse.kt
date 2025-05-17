package cvut.fel.zan.movieapp.data.remote.response

import com.google.gson.annotations.SerializedName
import cvut.fel.zan.movieapp.models.Movies

data class MovieResponse(
    @SerializedName("page")
    val page: Int,
    @SerializedName("results")
    val results: List<Movies>,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("total_results")
    val totalResults: Int
)
