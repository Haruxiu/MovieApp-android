package cvut.fel.zan.movieapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Routes(val route: String) {

    @Serializable
    data object WatchedMovies : Routes("WatchedMovies")
    @Serializable

    data object Splashscreen : Routes("Splashscreen")
    @Serializable

    data object MovieList : Routes("MovieList")
    @Serializable

    data object MovieDetails : Routes("MovieDetails")
    @Serializable

    data object UserProfile : Routes("UserProfile")
    @Serializable

    data class UserProfileEditor(
        val name: String,
        val surname: String,
        val avatarUri: String? = null
    ): Routes("UserProfileEditor")
    @Serializable

    data object MovieSeeAll: Routes("SeeAll")
    @Serializable

    data object MovieGenreWise: Routes("GenreWise")
    @Serializable

    data object MovieSearch: Routes("MovieSearch")

}
