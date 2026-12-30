package com.andikatp.devkit.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface DevkitDestination {
    val title: String
    val icon: ImageVector
}

@Serializable
data object DashboardDestination : DevkitDestination {
    override val title = "Dashboard"
    override val icon = Icons.Rounded.Dashboard
}

@Serializable
data object LogcatDestination : DevkitDestination {
    override val title = "Logcat"
    override val icon = Icons.Rounded.Terminal
}

@Serializable
data object ToolsDestination : DevkitDestination {
    override val title = "Tools"
    override val icon = Icons.Rounded.Build
}

@Serializable
data object PermissionsDestination : DevkitDestination {
    override val title = "Permissions"
    override val icon = Icons.Rounded.Security
}

val devkitTopLevelDestinations = listOf(
    DashboardDestination,
    LogcatDestination,
    ToolsDestination,
    PermissionsDestination
)
