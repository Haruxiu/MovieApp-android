package cvut.fel.zan.movieapp.data.remote.dto

import cvut.fel.zan.movieapp.data.local.Movie

data class MovieListResponse(
    val page: Int,
    val results: List<MovieDto>,
    val total_results: Int,
    val total_pages: Int
)

data class MovieDto(
    val id: Int,
    val title: String,
    val release_date: String,
    val genres: List<Genre>,
    val vote_average: Float,
    val poster_path: String?,
    val credits: Credits
)

data class Genre(
    val id: Int,
    val name: String
)

data class Credits(
    val cast: List<CastMember>,
    val crew: List<CrewMember>
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String
)

data class CrewMember(
    val id: Int,
    val name: String,
    val job: String
)


