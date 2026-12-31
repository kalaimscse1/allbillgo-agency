package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import com.resb.agencyonline.data.repository.onSuccess
import com.resb.agencyonline.data.repository.onFailure
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Base ViewModel with common functionality
abstract class BaseViewModel(
    protected val apiRepository: ApiRepository,
    protected val localRepository: LocalRepository,
) : ViewModel() {

    protected var activeJobs = mutableListOf<Job>()

    protected fun <T> executeRequest(
        onLoading: (Boolean) -> Unit = { _ -> },
        onSuccess: (T) -> Unit,
        onError: (String) -> Unit = { _ -> },
        block: suspend () -> Result<T>
    ) {
        val job = viewModelScope.launch {
            onLoading(true)
            val result = block()
            onLoading(false)
            result.onSuccess { data ->
                onSuccess(data)
            }.onFailure { _, message ->
                onError(message)
            }
        }
        activeJobs.add(job)
        job.invokeOnCompletion { activeJobs.remove(job) }
    }

    override fun onCleared() {
        activeJobs.forEach { it.cancel() }
        super.onCleared()
    }
}

// UI State base classes
sealed interface UiState<out T> {
    data class Loading(val message: String = "Loading...") : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>
    data object Idle : UiState<Nothing> { operator fun invoke() = this }
}

// Paginated UI State
sealed interface PaginatedUiState<out T> {
    data class Loading(val message: String = "Loading...") : PaginatedUiState<Nothing>
    data class Success<out T>(
        val items: List<T>,
        val hasMore: Boolean,
        val currentPage: Int,
        val totalPages: Int
    ) : PaginatedUiState<T>
    data class Error(val message: String, val throwable: Throwable? = null) : PaginatedUiState<Nothing>
    data class Empty(val message: String = "No data available") : PaginatedUiState<Nothing>
}

// Form State
sealed interface FormState {
    data object Valid : FormState { operator fun invoke() = this }
    data class Invalid(val errors: Map<String, String>) : FormState
    data object Submitting : FormState { operator fun invoke() = this }
    data object Submitted : FormState { operator fun invoke() = this }
    data class Error(val message: String) : FormState
}