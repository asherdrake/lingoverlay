package com.lingoverlay.viewmodel

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PermissionState(
    val hasNotificationPermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val mediaProjectionGranted: Boolean = false,
)

sealed class PermissionEvent {
    object RequestNotification : PermissionEvent()
    object OpenOverlaySettings : PermissionEvent()
    object LaunchMediaProjection : PermissionEvent()
    data class StartService(val resultCode: Int, val data: Intent) : PermissionEvent()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(PermissionState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<PermissionEvent>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun refresh() {
        val ctx = getApplication<Application>()
        _state.update { current ->
            current.copy(
                hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                } else {
                    true
                },
                hasOverlayPermission = Settings.canDrawOverlays(ctx),
            )
        }
    }

    fun requestNotification() { _events.tryEmit(PermissionEvent.RequestNotification) }
    fun requestOverlay() { _events.tryEmit(PermissionEvent.OpenOverlaySettings) }
    fun requestMediaProjection() { _events.tryEmit(PermissionEvent.LaunchMediaProjection) }

    fun onMediaProjectionResult(resultCode: Int, data: Intent) {
        _state.update { it.copy(mediaProjectionGranted = true) }
        _events.tryEmit(PermissionEvent.StartService(resultCode, data))
    }
}
