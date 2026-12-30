package com.andikatp.devkit.features.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PermissionCategory {
    RUNTIME,
    PRIVILEGED
}

data class PermissionItem(
    val id: String,
    val name: String,
    val description: String,
    val isGranted: Boolean,
    val isPrivileged: Boolean,
    val category: PermissionCategory
)

data class PermissionsUiState(
    val permissions: List<PermissionItem> = emptyList(),
    val grantedCount: Int = 0,
    val totalCount: Int = 0,
    val packageName: String = "com.andikatp.devkit",
    val adbCommand: String = "adb shell pm grant com.andikatp.devkit android.permission.WRITE_SECURE_SETTINGS"
)

class PermissionsViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext

    private val _uiState = MutableStateFlow(PermissionsUiState())
    val uiState: StateFlow<PermissionsUiState> = _uiState.asStateFlow()

    init {
        refreshPermissions()
    }

    @SuppressLint("InlinedApi")
    fun refreshPermissions() {
        viewModelScope.launch {
            val pkgName = context.packageName
            val permissionsList = mutableListOf<PermissionItem>()

            // 1. Internet (Normal permission, always granted)
            permissionsList.add(
                PermissionItem(
                    id = Manifest.permission.INTERNET,
                    name = "Internet Access",
                    description = "Provides full network connectivity for API calls, ping diagnostics, and socket streams.",
                    isGranted = true,
                    isPrivileged = false,
                    category = PermissionCategory.RUNTIME
                )
            )

            val writeSecureSettingsGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
            permissionsList.add(
                PermissionItem(
                    id = Manifest.permission.WRITE_SECURE_SETTINGS,
                    name = "Write Secure Settings",
                    description = "Optional access for changing debugging settings on the dashboard.",
                    isGranted = writeSecureSettingsGranted,
                    isPrivileged = true,
                    category = PermissionCategory.PRIVILEGED
                )
            )

            val grantedCount = permissionsList.count { it.isGranted }
            val totalCount = permissionsList.size

            _uiState.update {
                it.copy(
                    permissions = permissionsList,
                    grantedCount = grantedCount,
                    totalCount = totalCount,
                    packageName = pkgName,
                    adbCommand = "adb shell pm grant $pkgName android.permission.WRITE_SECURE_SETTINGS"
                )
            }
        }
    }
}
