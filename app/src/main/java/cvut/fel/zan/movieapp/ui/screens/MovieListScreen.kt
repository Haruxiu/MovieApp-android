package cvut.fel.zan.movieapp.ui.screens

import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import cvut.fel.zan.movieapp.data.remote.response.GenreResponse
import cvut.fel.zan.movieapp.data.remote.response.MovieResponse
import cvut.fel.zan.movieapp.data.repository.ApiCallResult
import cvut.fel.zan.movieapp.models.Genre
import cvut.fel.zan.movieapp.models.Movies
import cvut.fel.zan.movieapp.ui.components.ErrorStrip
import cvut.fel.zan.movieapp.ui.components.HomeGenre
import cvut.fel.zan.movieapp.ui.components.HomeHeader
import cvut.fel.zan.movieapp.ui.components.HomeSmallThumb
import cvut.fel.zan.movieapp.ui.components.HomeThumbRectWithTitle
import cvut.fel.zan.movieapp.ui.components.HomeThumbWithTitle
import cvut.fel.zan.movieapp.ui.components.ShowExitDialog
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.navigation.Routes
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.utils.AutoSlidingCarousel
import cvut.fel.zan.movieapp.utils.CenteredCircularProgressIndicator
import cvut.fel.zan.movieapp.utils.Constants
import cvut.fel.zan.movieapp.utils.Constants.Companion.discoverListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.nowPlayingAllListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.popularAllListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.upcomingListScreen
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import cvut.fel.zan.movieapp.utils.ShowError
import cvut.fel.zan.movieapp.utils.SimpleLightTopAppBar
import cvut.fel.zan.movieapp.utils.VerticalSpacer8
import org.koin.androidx.compose.getViewModel

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieHomeScreen(
    navController: NavHostController,
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?
) {
    var viewModel: MovieListViewModel = getViewModel()
    viewModel.registerNetwork(LocalContext.current)
    val networkResult by viewModel.networkType.collectAsState()

    Log.e("TAG_networkResult", "MovieHomeScreen: $networkResult")
    Scaffold(
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        topBar = {
        SimpleLightTopAppBar(
            "HomeScreen",
            { navController.navigate(Routes.MovieSearch) },
        )
    }) { padding: PaddingValues ->
        if (networkResult != "No Connection") {
            Column(modifier = Modifier.padding(padding)) {
                HomeScreen(viewModel, navController)
            }
        } else {
            NoInternetScreen()
        }
    }
}


@Composable
fun HomeScreen(viewModel: MovieListViewModel = getViewModel(),navController: NavHostController) {
    val showExitDialog = remember { mutableStateOf(false) }
    if (showExitDialog.value) {
        ShowExitDialog {
            showExitDialog.value = false
        }
    }
    BackHandler(enabled = true) {
        if (showExitDialog.value) {
            android.os.Process.killProcess(android.os.Process.myPid())
        } else {
            showExitDialog.value = true
        }
    }


    val discoveryMovieState by viewModel.discoveryMovieResponses.collectAsState()
    val trendingMovieState by viewModel.trendingMovieResponses.collectAsState()
    val nowPlayingMovieState by viewModel.nowPlayingMoviesResponses.collectAsState()
    val upcomingMovieState by viewModel.upcomingMoviesResponses.collectAsState()
    val genresMovieState by viewModel.genresMoviesResponses.collectAsState()
    val popularMovieState by viewModel.popularMoviesResponses.collectAsState()
    val moviesLazyPagingItems = viewModel.popularAllListState.collectAsLazyPagingItems()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        when (trendingMovieState) {
            is ApiCallResult.Success -> {
                val movies =
                    (trendingMovieState as ApiCallResult.Success<MovieResponse?>).data?.results.orEmpty()
                DisplayHomeSlider(movies.take(5))
            }

            is ApiCallResult.Error -> {
                val errorMessage = (trendingMovieState as ApiCallResult.Error).message
                ShowError(errorMessage)
            }

            is ApiCallResult.Loading -> {
                CenteredCircularProgressIndicator()
            }
        }
        VerticalSpacer8()

        when (genresMovieState) {
            is ApiCallResult.Success -> {

                val genres = (genresMovieState as ApiCallResult.Success<GenreResponse?>).data?.genres

                HomeHeader("Genres", {}, false)
                VerticalSpacer8()

                DisplayGenreList(genres, navController)
            }

            is ApiCallResult.Error -> {
                val errorMessage = (genresMovieState as ApiCallResult.Error).message
                ShowError(errorMessage)
            }

            is ApiCallResult.Loading -> {
                CenteredCircularProgressIndicator()
            }

        }
        VerticalSpacer8()

        when (nowPlayingMovieState) {
            is ApiCallResult.Success -> {

                val movies =
                    (nowPlayingMovieState as ApiCallResult.Success<MovieResponse?>).data?.results.orEmpty()
                HomeHeader(
                    "Now Playing",
                    { navController.navigate(Routes.MovieSeeAll.route + "/${nowPlayingAllListScreen}") },
                    true
                )
                /* val shuffledMediaList = movies.toMutableList()
                 shuffledMediaList.shuffle()*/

                DisplayMovieList(movies, navController)
            }

            is ApiCallResult.Error -> {
                val errorMessage = (nowPlayingMovieState as ApiCallResult.Error).message
                ShowError(errorMessage)
            }

            is ApiCallResult.Loading -> {
                CenteredCircularProgressIndicator()
            }

        }
        VerticalSpacer8()


        HomeHeader(
            title = "Popular Movies",
            onClick = { navController.navigate(Routes.MovieSeeAll.route + "/${popularAllListScreen}") },
            showMore = true
        )

        LazyRow {
            items(moviesLazyPagingItems.itemCount) { index ->
                val movie = moviesLazyPagingItems[index]
                if (movie != null && movie.id != null && movie.posterPath != null) {
                    HomeSmallThumb(
                        imageUrl = Constants.BASE_POSTER_IMAGE_URL + movie.posterPath
                    ) {
                        navController.navigate(Routes.MovieDetails.route + "/${movie.id}")
                    }
                }
            }

            moviesLazyPagingItems.apply {
                when {
                    loadState.refresh is LoadState.Loading -> {
                        item { CenteredCircularProgressIndicator() }
                    }

                    loadState.append is LoadState.Loading -> {
                        item { CenteredCircularProgressIndicator() }
                    }

                    loadState.refresh is LoadState.Error -> {
                        val e = loadState.refresh as LoadState.Error
                        item {
                            e.error.localizedMessage?.let {
                                ErrorStrip(message = it)
                            }
                        }
                    }

                    loadState.append is LoadState.Error -> {
                        val e = loadState.append as LoadState.Error
                        item {
                            e.error.localizedMessage?.let {
                                ErrorStrip(message = it)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (discoveryMovieState) {
            is ApiCallResult.Success -> {

                val movies =
                    (discoveryMovieState as ApiCallResult.Success<MovieResponse?>).data?.results.orEmpty()
                HomeHeader(
                    "Discover Movies \uD83C\uDF1F",
                    { navController.navigate(Routes.MovieSeeAll.route + "/${discoverListScreen}") },
                    true
                )
                DisplayDiscoverList(movies, navController)
            }

            is ApiCallResult.Error -> {
                val errorMessage = (discoveryMovieState as ApiCallResult.Error).message
                ShowError(errorMessage)
            }

            is ApiCallResult.Loading -> {
                CenteredCircularProgressIndicator()
            }

        }
        Spacer(modifier = Modifier.height(16.dp))


        when (upcomingMovieState) {
            is ApiCallResult.Success -> {
                val movies =
                    (upcomingMovieState as ApiCallResult.Success<MovieResponse?>).data?.results.orEmpty()
                HomeHeader(
                    "Upcoming Movies",
                    { navController.navigate(Routes.MovieSeeAll.route + "/${upcomingListScreen}") },
                    true
                )
                ShowUpcomingUi(movies, navController)
            }

            is ApiCallResult.Error -> {
                val errorMessage = (upcomingMovieState as ApiCallResult.Error).message
                ShowError(errorMessage)
            }

            is ApiCallResult.Loading -> {
                CenteredCircularProgressIndicator()
            }

        }
        Spacer(modifier = Modifier.height(16.dp))


    }
}

@Composable
fun DisplayHomeSlider(
    moviesList: List<Movies>,
) {
    Column {
        AutoSlidingCarousel(
            images = moviesList, modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(8.dp)
        )
    }
}

@Composable
fun ShowUpcomingUi(list: List<Movies>, navController: NavHostController) {
    LazyRow(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        state = rememberLazyListState()
    ) {
        items(list.size) { index ->
            list[index].let {
                HomeThumbWithTitle(it) {
                    navController.navigate(Routes.MovieDetails.route + "/${list[index].id}")
                }
            }
        }
    }
}

@Composable
fun DisplayDiscoverList(movies: List<Movies>, navController: NavHostController) {
    LazyRow {
        items(movies.size) { index ->
            movies[index].let {
                HomeThumbRectWithTitle(
                    Constants.BASE_BACKDROP_IMAGE_URL + it.backdropPath, it.title
                ) {
                    navController.navigate(Routes.MovieDetails.route + "/${it.id}")
                }
            }

        }
    }
}

@Composable
fun DisplayMovieList(movies: List<Movies>, navController: NavHostController) {
    LazyRow {
        items(movies.size) { index ->
            HomeSmallThumb(Constants.BASE_POSTER_IMAGE_URL + movies[index].posterPath) {
                navController.navigate(Routes.MovieDetails.route + "/${movies[index].id}")
            }
        }
    }
}

@Composable
fun DisplayGenreList(genre: List<Genre>?, navController: NavHostController) {
    LazyRow {
        items(genre!!.size) { index ->
            HomeGenre(genre[index].name) { navController.navigate(Routes.MovieGenreWise.route + "/${genre[index].id}" + "/${genre[index].name}") }
        }
    }
}
