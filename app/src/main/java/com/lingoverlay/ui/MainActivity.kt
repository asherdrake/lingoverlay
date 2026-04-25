package com.lingoverlay.ui

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.getSystemService
import androidx.lifecycle.lifecycleScope
import com.lingoverlay.service.OverlayService
import com.lingoverlay.viewmodel.MainViewModel
import com.lingoverlay.viewmodel.PermissionEvent
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val notificationPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.refresh() }

    private val overlaySettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { viewModel.refresh() }

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            viewModel.onMediaProjectionResult(result.resultCode, data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            viewModel.events.collect { event ->
                when (event) {
                    is PermissionEvent.RequestNotification -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermLauncher.launch(
                                android.Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    }
                    is PermissionEvent.OpenOverlaySettings -> {
                        overlaySettingsLauncher.launch(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName"),
                            )
                        )
                    }
                    is PermissionEvent.LaunchMediaProjection -> {
                        val mgr = getSystemService<MediaProjectionManager>()!!
                        mediaProjectionLauncher.launch(mgr.createScreenCaptureIntent())
                    }
                    is PermissionEvent.StartService -> {
                        val serviceIntent = Intent(this@MainActivity, OverlayService::class.java)
                            .apply {
                                action = OverlayService.ACTION_START
                                putExtra(OverlayService.EXTRA_RESULT_CODE, event.resultCode)
                                putExtra(OverlayService.EXTRA_PROJECTION_DATA, event.data)
                            }
                        startForegroundService(serviceIntent)
                    }
                }
            }
        }

        setContent {
            MaterialTheme {
                Surface {
                    val state by viewModel.state.collectAsState()
                    PermissionScreen(
                        state = state,
                        onRequestNotification = viewModel::requestNotification,
                        onRequestOverlay = viewModel::requestOverlay,
                        onRequestMediaProjection = viewModel::requestMediaProjection,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }
}
