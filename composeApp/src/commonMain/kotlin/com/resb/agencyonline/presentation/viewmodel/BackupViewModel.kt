package com.resb.agencyonline.presentation.viewmodel


import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BackupViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface BackupState {
        data class Loading(val message: String = "Processing...") : BackupState
        data class Success(val response: BackupResponse) : BackupState
        data class Error(val message: String) : BackupState
        data object Idle : BackupState
    }

    private val _backupState = MutableStateFlow<BackupState>(BackupState.Idle)
    val backupState = _backupState.asStateFlow()

    private val _statusState = MutableStateFlow<BackupStatusResponse?>(null)
    val statusState = _statusState.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow<Long>(0)
    val lastSyncTimestamp = _lastSyncTimestamp.asStateFlow()

    init {
        loadBackupStatus()
        loadLastSyncTimestamp()
    }

    fun loadBackupStatus() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: BackupStatusResponse ->
                _statusState.value = response
            },
            onError = { _ -> }
        ) {
            apiRepository.getBackupStatus()
        }
    }

    fun loadLastSyncTimestamp() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { timestamp: Long ->
                _lastSyncTimestamp.value = timestamp
            },
            onError = { _ -> }
        ) {
            apiRepository.getLastSyncTimestamp()
        }
    }

    fun triggerBackup() {
        _backupState.value = BackupState.Loading("Creating backup...")
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: BackupResponse ->
                _backupState.value = BackupState.Success(response)
                loadBackupStatus()
            },
            onError = { message ->
                _backupState.value = BackupState.Error(message)
            }
        ) {
            apiRepository.triggerBackup()
        }
    }

    fun downloadBackup(backupId: String, downloadUrl: String) {
        // Implemented in UI layer using platform-specific code
    }

    fun refreshAll() {
        loadBackupStatus()
        loadLastSyncTimestamp()
    }
}