package handbook.android.assignments.apiintegration.domain

sealed interface Resource<out T> {
    data object Loading : Resource<Nothing>

    data class Success<T>(val value: T) : Resource<T>

    data class Error(val message: String) : Resource<Nothing>
}
