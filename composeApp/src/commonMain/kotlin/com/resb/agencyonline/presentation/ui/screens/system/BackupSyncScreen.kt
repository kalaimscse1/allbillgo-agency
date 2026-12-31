package com.resb.agencyonline.presentation.ui.screens.system

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.BackupStatusResponse
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.BackupViewModel

@Composable
fun BackupSyncScreen(viewModel: BackupViewModel = org.koin.compose.koinInject()) {
    val backupState by viewModel.backupState.collectAsStateWithLifecycle()
    val status by viewModel.statusState.collectAsStateWithLifecycle()
    val lastSyncTimestamp by viewModel.lastSyncTimestamp.collectAsStateWithLifecycle()
    var autoSync by remember { mutableStateOf(false) }
    var wifiOnly by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Backup & Sync",
                actions = {
                    IconButton(onClick = viewModel::refreshAll) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh backup status")
                    }
                },
            )
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StatusCard(status, lastSyncTimestamp)
                BackupCard(backupState, viewModel::triggerBackup)
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Sync settings", style = MaterialTheme.typography.titleMedium)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Auto sync")
                            Switch(checked = autoSync, onCheckedChange = { autoSync = it })
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Sync on Wi-Fi only")
                            Switch(checked = wifiOnly, onCheckedChange = { wifiOnly = it })
                        }
                        TextButton(onClick = viewModel::refreshAll) {
                            Icon(Icons.Default.CloudSync, contentDescription = null)
                            Text("Refresh sync status")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCard(status: BackupStatusResponse?, lastSyncTimestamp: Long) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Backup status", style = MaterialTheme.typography.titleMedium)
            }
            StatusRow("Last backup", status?.lastBackupAt ?: "Never")
            StatusRow("Backup result", status?.lastBackupStatus ?: "Unknown")
            StatusRow("Next scheduled backup", status?.nextScheduledBackup ?: "Not scheduled")
            StatusRow("Automatic backup", if (status?.autoBackupEnabled == true) "Enabled" else "Disabled")
            StatusRow("Last sync", if (lastSyncTimestamp > 0) lastSyncTimestamp.toString() else "Never")
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value)
    }
}

@Composable
private fun BackupCard(state: BackupViewModel.BackupState, onCreate: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Create backup", style = MaterialTheme.typography.titleMedium)
            }
            when (state) {
                BackupViewModel.BackupState.Idle -> Button(onClick = onCreate) { Text("Create backup now") }
                is BackupViewModel.BackupState.Loading -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator()
                        Text(state.message)
                    }
                }
                is BackupViewModel.BackupState.Success -> {
                    Text("Backup created: ${state.response.fileName ?: state.response.backupId}")
                    state.response.fileSize?.let { Text("Size: ${formatBytes(it)}") }
                    state.response.downloadUrl?.let { Text("Download URL: $it") }
                    Button(onClick = onCreate) { Text("Create another backup") }
                }
                is BackupViewModel.BackupState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onCreate) { Text("Retry") }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kilobytes = bytes / 1024
    if (kilobytes < 1024) return "$kilobytes KB"
    return "${kilobytes / 1024} MB"
}
