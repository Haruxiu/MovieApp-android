package cvut.fel.zan.movieapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Routes(val route: String) {

    @Serializable
    data object Splashscreen : Routes("Splashscreen")

    @Serializable
    data object MovieList : Routes("MovieList")

    @Serializable
    data class MovieEditor(val movieId: Long) : Routes("MovieList/$movieId")

    @Serializable
    data object UserProfile : Routes("UserProfile")

    @Serializable
    data class UserProfileEditor(
        val name: String,
        val surname: String,
        val preferredGenres: List<String>
    ): Routes("UserProfileEditor")

    @Serializable
    data object RandomMovie : Routes("RandomMovie")
}
