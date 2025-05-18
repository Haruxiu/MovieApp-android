package cvut.fel.zan.movieapp.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import cvut.fel.zan.movieapp.R
import cvut.fel.zan.movieapp.models.Movies
import cvut.fel.zan.movieapp.ui.components.ErrorStrip
import cvut.fel.zan.movieapp.ui.components.MovieItemSeeAll
import cvut.fel.zan.movieapp.ui.navigation.BottomNavigationItem
import cvut.fel.zan.movieapp.ui.navigation.Routes
import cvut.fel.zan.movieapp.ui.viewmodels.MovieListViewModel
import cvut.fel.zan.movieapp.utils.CenteredTopBar
import cvut.fel.zan.movieapp.utils.Constants.Companion.discoverListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.nowPlayingAllListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.popularAllListScreen
import cvut.fel.zan.movieapp.utils.Constants.Companion.upcomingListScreen
import cvut.fel.zan.movieapp.utils.MainBottomNavigation
import org.koin.androidx.compose.getViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SeeAllScreen(
    selectedTitle: String,
    navController: NavHostController,
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?
) {
    val viewModel: MovieListViewModel = getViewModel()
    var allMoviesPagination: LazyPagingItems<Movies>? = null
    var title = ""
    BackHandler(
        enabled = true
    ) {
        navController.popBackStack()
    }

    when (selectedTitle) {
        nowPlayingAllListScreen -> {
            title = stringResource(id = R.string.nowPlaying)
            allMoviesPagination = viewModel.nowPlayingAllListState.collectAsLazyPagingItems()
        }

        discoverListScreen -> {
            title = stringResource(id = R.string.discover)
            allMoviesPagination = viewModel.discoverListState.collectAsLazyPagingItems()

        }

        upcomingListScreen -> {
            title = stringResource(id = R.string.upcoming)
            allMoviesPagination = viewModel.upcomingListState.collectAsLazyPagingItems()

        }

        popularAllListScreen -> {
            title = stringResource(id = R.string.popular)
            allMoviesPagination = viewModel.popularAllListState.collectAsLazyPagingItems()
        }

        else -> ""
    }
    Scaffold(
        bottomBar = { MainBottomNavigation(mainBottomNavigationItems, currentRoute) },
        topBar = {
            CenteredTopBar(title,
                { navController.navigate(Routes.MovieSearch) },
                { navController.navigate(Routes.MovieList) })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            val listState = rememberLazyGridState()
            LazyVerticalGrid(
                state = listState,
                contentPadding = PaddingValues(top = 16.dp),
                columns = GridCells.Adaptive(150.dp),
            ) {
                items(allMoviesPagination!!.itemCount) { i ->
                    allMoviesPagination.get(i)?.let {
                        MovieItemSeeAll(
                            it,
                            navController
                        )
                    }
                }
                allMoviesPagination.apply {
                    when {
                        loadState.refresh is LoadState.Loading -> {
                            item {
                                Box(
                                    contentAlignment = Center, modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        loadState.append is LoadState.Loading -> {
                            item {
                                Box(
                                    contentAlignment = Center, modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        loadState.refresh is LoadState.Error -> {
                            val e = allMoviesPagination.loadState.refresh as LoadState.Error
                            item { e.error.localizedMessage?.let { ErrorStrip(message = it) } }
                        }

                        loadState.append is LoadState.Error -> {
                            val e = allMoviesPagination.loadState.append as LoadState.Error
                            item { e.error.localizedMessage?.let { ErrorStrip(message = it) } }
                        }
                    }
                }
            }

        }


    }

}



fun LazyGridScope.header(
    content: @Composable LazyGridItemScope.() -> Unit
) {
    item(span = { GridItemSpan(this.maxLineSpan) }, content = content)
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GenreWiseMoviesScreen(
    genId: String,
    genName: String,
    navController: NavController,
) {
    val viewModel: MovieListViewModel = getViewModel()

    viewModel.setGenreData(genId.toInt())

    var genresWiseMoviePagination: LazyPagingItems<Movies>? = null
    var title = ""
    BackHandler(
        enabled = true
    ) {
        navController.popBackStack()
    }

    title = genName
    genresWiseMoviePagination = viewModel.genresWiseMovieListState?.collectAsLazyPagingItems()
    Scaffold(
        topBar = {
            CenteredTopBar(title,
                { navController.navigate(Routes.MovieSearch.route) },
                { navController.navigate(Routes.MovieList.route) })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            val listState = rememberLazyGridState()
            LazyVerticalGrid(
                state = listState,
                contentPadding = PaddingValues(top = 16.dp),
                columns = GridCells.Adaptive(150.dp),
            ) {
                items(genresWiseMoviePagination!!.itemCount) { i ->
                    genresWiseMoviePagination.get(i)?.let {
                        MovieItemSeeAll(
                            it,
                            navController
                        )
                    }
                }
                genresWiseMoviePagination.apply {
                    when {
                        loadState.refresh is LoadState.Loading -> {
                            item {
                                Box(
                                    contentAlignment = Center, modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        loadState.append is LoadState.Loading -> {
                            item {
                                Box(
                                    contentAlignment = Center, modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        loadState.refresh is LoadState.Error -> {
                            val e = genresWiseMoviePagination.loadState.refresh as LoadState.Error
                            Log.e("TAG_LoadState", "GenreWiseMoviesScreen: "+ e.error)
                            item { e.error.localizedMessage?.let { ErrorStrip(message = it) } }
                        }

                        loadState.append is LoadState.Error -> {
                            val e = genresWiseMoviePagination.loadState.append as LoadState.Error
                            item { e.error.localizedMessage?.let { ErrorStrip(message = it) } }
                        }
                    }
                }
            }

        }


    }

}