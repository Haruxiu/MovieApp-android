package cvut.fel.zan.movieapp.ui.components

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.rememberAsyncImagePainter
import cvut.fel.zan.movieapp.R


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

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun ProfileHeader(
    name: String,
    surname: String,
    avatarUri: String?,
    onAvatarTap: () -> Unit
) {
    val context = LocalContext.current
    var bitmap: ImageBitmap? = null

    avatarUri?.let {
        runCatching {
            val src = ImageDecoder.createSource(context.contentResolver, Uri.parse(it))
            ImageDecoder.decodeBitmap(src).asImageBitmap()
        }.onSuccess { bitmap = it }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(2.dp, Color.Gray, CircleShape)
                .clickable { onAvatarTap() },
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!,
                    contentDescription = "User avatar",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = rememberAsyncImagePainter(R.drawable.profile_placeholder),
                    contentDescription = "Default avatar",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "$name $surname".trim(), style = MaterialTheme.typography.headlineSmall)
        if (name.isBlank() && surname.isBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "No user information available", style = MaterialTheme.typography.bodySmall)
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
fun UserAchievements(movies: List<MyMoviesModel>) {
    val totalWatched = movies.size
    val context = LocalContext.current

    val genreCounts = getGenreStats(movies)
    val threshold = 5

    val achievements = mutableListOf<String>()

    if (totalWatched >= 10) {
        achievements.add("🏆 Movie Buff – Watched 10+ movies")
    }

    genreCounts
        .filterValues { it >= threshold }
        .forEach { (genre, count) ->
            achievements.add("🏆 $genre Fan – Watched $count $genre movies")
        }

    // Show toast messages for new achievements
    LaunchedEffect(achievements) {
        achievements.forEach {
            Toast.makeText(context, "🎉 Achievement Unlocked: $it", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Achievements", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (achievements.isEmpty()) {
            Text("Watch more movies to unlock achievements!")
        } else {
            achievements.forEach { Text(it) }
        }
    }
}


fun getGenreStats(movies: List<MyMoviesModel>): Map<String, Int> {
    return movies
        .flatMap { it.genreNames }
        .groupingBy { it }
        .eachCount()
}




