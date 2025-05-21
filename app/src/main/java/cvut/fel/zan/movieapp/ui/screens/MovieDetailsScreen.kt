package cvut.fel.zan.movieapp.ui.screens

import android.app.AlarmManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.compose.rememberAsyncImagePainter
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.data.db.MyMoviesModel
import cvut.fel.zan.movieapp.data.remote.response.MovieDetailsDTO
import cvut.fel.zan.movieapp.data.remote.response.MovieResponse
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import cvut.fel.zan.movieapp.models.Cast
import cvut.fel.zan.movieapp.ui.components.HomeSmallThumb
import cvut.fel.zan.movieapp.ui.components.RatingDialog
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.navigation.Routes
import cvut.fel.zan.movieapp.ui.viewmodels.MovieDetailsViewModel
import cvut.fel.zan.movieapp.ui.viewmodels.WatchedMoviesViewModel
import cvut.fel.zan.movieapp.utils.CenteredCircularProgressIndicator
import cvut.fel.zan.movieapp.utils.Constants
import cvut.fel.zan.movieapp.utils.Constants.Companion.BASE_POSTER_IMAGE_URL
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import cvut.fel.zan.movieapp.utils.ShowError
import cvut.fel.zan.movieapp.utils.netflixFamily
import cvut.fel.zan.movieapp.utils.scheduleLowRatingNotification
import cvut.fel.zan.movieapp.utils.scheduleNotification
import org.koin.androidx.compose.getViewModel
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.jvm.java

@Composable
fun MovieDetailsScreen(
    navController: NavHostController,
    movieId: String,
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?
) {
    var primaryColor = Color(0xFF001945)
    var viewModel: MovieDetailsViewModel = getViewModel()
    var watchedMoviesViewModel: WatchedMoviesViewModel = getViewModel()
    val detailsMovieState by viewModel.detailsMovieResponses.collectAsState()
    val castMovieState by viewModel.castMovieResponses.collectAsState()
    val similarMovieState by viewModel.similarMovieResponses.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchMoviesDetails(movieId)
        viewModel.fetchSimilarMovies(movieId)
        viewModel.fetchCasteOfMovies(movieId)
    }

    Scaffold(
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(primaryColor)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            when (detailsMovieState) {
                is ApiCallResult.Success -> {
                    val moviesInfo = (detailsMovieState as ApiCallResult.Success<MovieDetailsDTO?>).data
                    DisplayMovieData(moviesInfo, navController, watchedMoviesViewModel)
                }
                is ApiCallResult.Error -> {
                    ShowError((detailsMovieState as ApiCallResult.Error).message)
                }
                is ApiCallResult.Loading -> {
                    CenteredCircularProgressIndicator()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (castMovieState) {
                is ApiCallResult.Success -> {
                    val castList =
                        (castMovieState as ApiCallResult.Success<List<Cast>?>).data
                            ?: emptyList()
                    CastMediaSection(castList)
                }
                is ApiCallResult.Error -> {
                    ShowError((castMovieState as ApiCallResult.Error).message)
                }
                is ApiCallResult.Loading -> {
                    CenteredCircularProgressIndicator()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (similarMovieState) {
                is ApiCallResult.Success -> {
                    val movieList = (similarMovieState as ApiCallResult.Success<MovieResponse?>).data
                    if (movieList != null) {
                        SimilarMediaSection(movieList, navController)
                    }
                }
                is ApiCallResult.Error -> {
                    ShowError((similarMovieState as ApiCallResult.Error).message)
                }
                is ApiCallResult.Loading -> {
                    CenteredCircularProgressIndicator()
                }
            }
        }
    }
}


@Composable
fun CastMediaSection(castList: List<Cast>) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cast",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = netflixFamily,
                fontSize = 18.sp
            )
        }
        LazyRow(
            modifier = Modifier.padding(
                start = 22.dp, end = 22.dp, top = 8.dp, bottom = 0.dp
            )
        ) {
            items(castList.size) { index ->
                CastMemberItem(castList[index])
            }
        }
    }


}

@Composable
fun CastMemberItem(cast: Cast) {
    Box(
        modifier = Modifier
            .padding(8.dp)
            .width(120.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        if (cast.profilePath != null) {
            Image(
                painter = rememberAsyncImagePainter(model = BASE_POSTER_IMAGE_URL + cast.profilePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                Image(
                    painter = painterResource(R.drawable.person_24px),
                    contentDescription = "Cast Member Placeholder",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black), startY = 100f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Text(
                text = cast.name, style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontFamily = netflixFamily,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )
            )
        }
    }


}

@Composable
fun DisplayMovieData(
    moviesInfo: MovieDetailsDTO?,
    navController: NavHostController,
    watchedMoviesViewModel: WatchedMoviesViewModel
) {
    watchedMoviesViewModel.exist(moviesInfo!!.id)
    var  exist = watchedMoviesViewModel.exist.value

    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedRating: Double by remember { mutableStateOf(5.0) }


    Log.e("TAG_exist_>", "DisplayMovieData: $exist")
    var context = LocalContext.current
    val date = SimpleDateFormat.getDateInstance().format(Date())


    val myListMovie = MyMoviesModel(
        id = moviesInfo.id,
        imagePath = moviesInfo.posterPath,
        title = moviesInfo.title,
        releaseDate = moviesInfo.releaseDate,
        rating = moviesInfo.voteAverage,
        addedOn = date,
        myRating = selectedRating,
        genreNames = moviesInfo.genres.map { it.name }
    )
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {

            Image(painter = rememberAsyncImagePainter(Constants.BASE_BACKDROP_IMAGE_URL + moviesInfo.backdropPath),
                contentDescription = "Backdrop Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .graphicsLayer {
                        alpha = 0.7f
                    })
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black), startY = 100f
                        )
                    )
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                tint = Color.White,
                contentDescription = "go back",
                modifier = Modifier
                    .clickable {
                        navController.popBackStack()
                    }
                    .padding(start = 16.dp, top = 16.dp)
            )
            Image(
                painter = rememberAsyncImagePainter(BASE_POSTER_IMAGE_URL + moviesInfo.posterPath),
                contentDescription = "Poster Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(160.dp)
                    .height(240.dp)
                    .offset(y = 75.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(8.dp))
            )
            IconButton(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 4.dp),
                onClick = {
                    if (exist != 0) {
                        watchedMoviesViewModel.removeFromMyList(id = moviesInfo.id)
                        Toast.makeText(
                            context,
                            "Remove From your Watched List",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {
                        showRatingDialog = true
                    }
                }) {
                Icon(
                    painter = painterResource( if (exist != 0) {
                        R.drawable.beenhere_24px
                    } else {
                        R.drawable.bookmark_24px
                    }),
                    tint = Color.White,
                    contentDescription = "Review"
                )
            }

        }
        Spacer(modifier = Modifier.height(80.dp))
        Text(
            text = moviesInfo.title,
            fontFamily = netflixFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 25.sp,
            textAlign = TextAlign.Center,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.Center
            ) {
                items(moviesInfo.genres.size) { index ->
                    GenreChip(genre = moviesInfo.genres[index].name)
                }
            }

        }
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(8.dp)
            ) {
                val context = LocalContext.current
                MovieField(context.getString(R.string.release_date), moviesInfo.releaseDate)
                MovieField("Duration", moviesInfo.runtime.toString() + " min.")
                MovieField("Rating", "⭐ " + moviesInfo.voteAverage)
                MovieField("Language", moviesInfo.spokenLanguages[0].name)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        moviesInfo.overview?.let { OverviewSection(it, moviesInfo.tagline) }

    }

    if (showRatingDialog) {
        RatingDialog(
            currentRating = selectedRating,
            onConfirm = { rating ->
                selectedRating = rating
                watchedMoviesViewModel.addToMyList(
                    myListMovie.copy(myRating = rating)
                )
                Toast.makeText(
                    context,
                    "Added to your Watched List with $rating⭐",
                    Toast.LENGTH_SHORT
                ).show()

                if (rating <= 3.0) {
                    val alarmManager = context.getSystemService(AlarmManager::class.java)
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                        context.scheduleLowRatingNotification(
                            movieTitle = myListMovie.title,
                            rating = rating
                        )
                    }
                }

                showRatingDialog = false
            },
            onDismiss = { showRatingDialog = false }
        )
    }



}

@Composable
fun OverviewSection(overview: String, tagline: String?) {
    Column {
        Text(
            modifier = Modifier.padding(horizontal = 22.dp),
            text = tagline!!,
            fontFamily = netflixFamily,
            fontSize = 17.sp,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))


        Text(
            modifier = Modifier.padding(horizontal = 22.dp),
            text = overview,
            fontFamily = netflixFamily,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 16.sp
        )

    }
}

@Composable
fun GenreChip(genre: String) {
    Card(
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(2.dp, Color.White),
        modifier = Modifier.padding(end = 8.dp)
    ) {
        Text(
            text = genre,
            color = Color.White,
            fontFamily = netflixFamily,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(8.dp),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun MovieField(name: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = name,
            fontFamily = netflixFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            letterSpacing = 1.sp,
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = value,
            fontFamily = netflixFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp),
        )
    }
}

@Composable
fun SimilarMediaSection(
    media: MovieResponse,
    navController: NavHostController,
) {
    val mediaList = media.results
    if (mediaList.isNotEmpty()) Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Similar Movies",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = netflixFamily,
                fontSize = 18.sp
            )


        }
        LazyRow(
            modifier = Modifier.padding(
                start = 22.dp, end = 22.dp, top = 8.dp, bottom = 16.dp
            )
        ) {
            items(media.results.size) {
                HomeSmallThumb(
                    BASE_POSTER_IMAGE_URL + mediaList[it].posterPath
                ) {
                    navController.navigate(Routes.MovieDetails.route + "/${mediaList[it].id}")
                }
            }
        }
    }

}