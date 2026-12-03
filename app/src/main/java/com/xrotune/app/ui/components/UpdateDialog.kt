package com.xrotune.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xrotune.app.data.update.UpdateController
import com.xrotune.app.ui.theme.Encore

@Composable
fun UpdateDialog(
    state: UpdateController.State,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onSkip: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is UpdateController.State.Available -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Encore.colors.elevated,
            title = { Text("Update available · v${state.release.version}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightInMaxNotes()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = state.release.notes.ifBlank { "Bug fixes and playback improvements." },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.release.apkSize > 0) {
                        Text(
                            text = "Download size: ${"%.1f".format(state.release.apkSize / 1048576.0)} MB",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDownload) { Text("Update now", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onSkip) { Text("Skip version") }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onDismiss) { Text("Later") }
                }
            }
        )

        is UpdateController.State.Downloading -> AlertDialog(
            onDismissRequest = {},
            containerColor = Encore.colors.elevated,
            title = { Text("Downloading v${state.release.version}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LinearProgressIndicator(
                        progress = { state.percent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Encore.colors.green,
                        trackColor = Encore.colors.contrasting
                    )
                    Text(
                        text = "${state.percent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {}
        )

        is UpdateController.State.Ready -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Encore.colors.elevated,
            title = { Text("Ready to install v${state.release.version}") },
            text = {
                Text(
                    text = "XroTune will ask the system to install the update. Your downloads and playlists stay untouched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = onInstall) { Text("Install", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Later") } }
        )

        is UpdateController.State.Failed -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Encore.colors.elevated,
            title = { Text("Update failed") },
            text = {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = { TextButton(onClick = onRetry) { Text("Retry") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
        )

        else -> Unit
    }
}

private fun Modifier.heightInMaxNotes(): Modifier =
    this.then(Modifier.heightIn(max = 180.dp).padding(end = 4.dp))
