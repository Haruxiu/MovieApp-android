package cvut.fel.zan.movieapp.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cvut.fel.zan.movieapp.data.local.UserProfile
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.ui.viewmodels.UserProfileUiState


@Composable
fun ProfileStats(movies: List<MyMoviesModel>) {
    val totalWatched = movies.size
    val averageRating = movies.mapNotNull { it.myRating }.average().takeIf { it.isFinite() } ?: 0.0
    val highestRated = movies.maxByOrNull { it.myRating ?: 0.0 }?.title ?: "N/A"

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Statistics", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Total Watched: $totalWatched")
        Text(text = "Average Rating: ${String.format("%.1f", averageRating)}")
        Text(text = "Top Movie: $highestRated")
    }
}


@Composable
fun MyRatedMovies(movies: List<MyMoviesModel>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "My Rated Movies", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        movies.filter { it.myRating != null }.forEach { movie ->
            Text(
                text = "${movie.title} (${movie.releaseDate}) - ★ ${String.format("%.1f", movie.myRating)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (movies.none { it.myRating != null }) {
            Text(
                text = "You haven't rated any movies yet.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileAppBar(
    onEditClick: () -> Unit,
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = { Text(text = "User Profile") },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        actions = {
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profile"
                )
            }
        }
    )
}

@Composable
fun ProfileHeader(userProfile: UserProfile) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 4.dp,
        ) {
            Image(
                painter = painterResource(id = R.drawable.profile_placeholder),
                contentDescription = "User avatar",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${userProfile.name} ${userProfile.surname}".trim(),
            style = MaterialTheme.typography.headlineSmall
        )

        if (userProfile.name.isBlank() && userProfile.surname.isBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "No user information available",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
fun LastWatchedMovie(movie: MyMoviesModel?) {
    if (movie == null) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Last Watched Movie", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("${movie.title} (${movie.releaseDate}) - ★ ${movie.myRating ?: "N/A"}")
    }
}

@Composable
fun UserAchievements(totalWatched: Int, totalRated: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Achievements", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (totalWatched >= 10) Text("🏆 Movie Buff: Watched 10+ movies")
        if (totalRated >= 5) Text("⭐ Critic: Rated 5+ movies")

    }
}




