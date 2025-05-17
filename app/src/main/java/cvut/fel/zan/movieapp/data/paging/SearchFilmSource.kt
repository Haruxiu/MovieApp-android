package cvut.fel.zan.movieapp.data.paging

import android.graphics.pdf.LoadParams
import cvut.fel.zan.movieapp.data.remote.ApiService
import cvut.fel.zan.movieapp.models.Search
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
import androidx.paging.PagingSource
import androidx.paging.PagingState


class SearchFilmSource(
    private val api: ApiService,
    private val searchParams: String,
    private val includeAdult: Boolean
) : PagingSource<Int, Search>() {
    override fun getRefreshKey(state: PagingState<Int, Search>): Int? = state.anchorPosition
    var error = 0
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Search> {
        return try {
            val nextPage = params.key ?: 1
            delay(3000L)

            /*error++
            if (error ==3)
                throw IOException(" Custom error here")*/

            val searchMovies = api.multiSearch(
                page = nextPage,
                searchParams = searchParams,
                includeAdult = includeAdult
            )
            LoadResult.Page(
                data = searchMovies.results,
                prevKey = if (nextPage == 1) null else nextPage - 1,
                nextKey = if (searchMovies.results.isEmpty()) null else searchMovies.page + 1
            )
        } catch (e: IOException) {
            return LoadResult.Error(e)
        } catch (e: HttpException) {
            return LoadResult.Error(e)
        }
    }
}