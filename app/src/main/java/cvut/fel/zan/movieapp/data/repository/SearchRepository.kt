package cvut.fel.zan.movieapp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import cvut.fel.zan.movieapp.data.paging.SearchFilmSource
import cvut.fel.zan.movieapp.data.remote.ApiService
import cvut.fel.zan.movieapp.models.Search
import kotlinx.coroutines.flow.Flow

class SearchRepository (
    private val apiService: ApiService
) {

    fun multiSearch(searchParams: String, includeAdult: Boolean): Flow<PagingData<Search>> {
        return Pager(
            config = PagingConfig(enablePlaceholders = false, pageSize = 20),
            pagingSourceFactory = {
                SearchFilmSource(api = apiService, searchParams = searchParams, includeAdult)
            }
        ).flow
    }
}