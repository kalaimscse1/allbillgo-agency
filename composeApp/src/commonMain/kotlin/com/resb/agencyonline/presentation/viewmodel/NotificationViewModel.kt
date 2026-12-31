package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading notifications...") : ListState
        data class Success(
            val notifications: List<NotificationResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20

    init {
        loadNotifications()
    }

    fun loadNotifications(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<NotificationResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.notifications
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(notifications = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getNotifications(currentPage, pageSize)
        }
    }

    fun loadMoreNotifications() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadNotifications(append = true)
    }

    fun markAsRead(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { _ -> }) {
            apiRepository.markNotificationRead(id)
        }
    }

    fun markAllAsRead(onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { _ -> }) {
            apiRepository.markAllNotificationsRead()
        }
    }
}