package cvut.fel.zan.movieapp.data.local

data class Movie(
    val id: Long = 0,
    val title: String = "",
    val director: String = "",
    val releaseYear: Int = 0,
    val genre: String = "",
    val rating: Float = 0.0f,
    val posterUrl: String = ""
)
