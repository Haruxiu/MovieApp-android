package cvut.fel.zan.movieapp.data.repository

sealed class ApiCallResult<out T> {
    data object Loading : ApiCallResult<Nothing>()
    data class Success<T>(val data: T) : ApiCallResult<T>()
    data class Error(val message: String) : ApiCallResult<Nothing>()
}