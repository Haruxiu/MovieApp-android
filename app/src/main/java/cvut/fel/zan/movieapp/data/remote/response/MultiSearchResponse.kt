package cvut.fel.zan.movieapp.data.remote.response

import com.google.gson.annotations.SerializedName
import cvut.fel.zan.movieapp.models.Search

class MultiSearchResponse(
    @SerializedName("page")
    val page: Int,
    @SerializedName("results")
    val results: List<Search>,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("total_results")
    val totalResults: Int
)
