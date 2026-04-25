package com.lingoverlay.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lingoverlay.viewmodel.PermissionState

@Composable
fun PermissionScreen(
    state: PermissionState,
    onRequestNotification: () -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestMediaProjection: () -> Unit,
) {
    val allPrereqsGranted = state.hasNotificationPermission && state.hasOverlayPermission

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Lingoverlay", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Grant the permissions below to begin.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(40.dp))

        PermissionRow(
            label = "Notifications",
            description = "Required to show the persistent service notification",
            granted = state.hasNotificationPermission,
            onClick = onRequestNotification,
        )
        Spacer(Modifier.height(20.dp))
        PermissionRow(
            label = "System Overlay",
            description = "Required to draw highlights over other apps",
            granted = state.hasOverlayPermission,
            onClick = onRequestOverlay,
        )
        Spacer(Modifier.height(40.dp))

        Button(
            onClick = onRequestMediaProjection,
            enabled = allPrereqsGranted && !state.mediaProjectionGranted,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.mediaProjectionGranted) "Overlay Running" else "Start Screen Overlay"
            )
        }
    }
}

@Composable
private fun PermissionRow(
    label: String,
    description: String,
    granted: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (granted) {
            Text(
                "Granted",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 16.dp),
            )
        } else {
            Button(onClick = onClick, modifier = Modifier.padding(start = 16.dp)) {
                Text("Grant")
            }
        }
    }
}
