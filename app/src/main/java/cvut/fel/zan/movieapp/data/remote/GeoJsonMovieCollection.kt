package cvut.fel.zan.movieapp.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class GeoJsonMovieCollection(
    val type: String,
    val features: List<GeoJsonMovieFeature>
)

@Serializable
data class GeoJsonMovieFeature(
    val type: String,
    val properties: MovieProperties,
    val geometry: Geometry? = null // Nepovinné, pokud filmy nemají lokaci
)

@Serializable
data class MovieProperties(
    val id: Long,
    val title: String,
    val director: String,
    val releaseYear: Int,
    val genre: String,
    val rating: Float,
    val posterUrl: String
)

@Serializable
data class Geometry(
    val type: String, // Optional – můžeš smazat, pokud to nepoužíváš
    val coordinates: List<Double>
)
