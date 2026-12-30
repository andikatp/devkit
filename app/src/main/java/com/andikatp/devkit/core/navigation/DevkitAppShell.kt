package com.andikatp.devkit.core.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.andikatp.devkit.features.dashboard.ConsoleBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.andikatp.devkit.features.dashboard.DashboardScreen
import com.andikatp.devkit.features.logcat.LogcatScreen
import com.andikatp.devkit.features.tools.ToolsScreen
import com.andikatp.devkit.features.permissions.PermissionsScreen
import com.andikatp.devkit.core.theme.DevkitTheme

class TopLevelBackStack<T : Any>(startKey: T) {
    private var topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
        startKey to mutableStateListOf(startKey)
    )

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack = mutableStateListOf(startKey)

    private fun updateBackStack() =
        backStack.apply {
            clear()
            addAll(topLevelStacks.flatMap { it.value })
        }

    fun addTopLevel(key: T) {
        if (topLevelStacks[key] == null) {
            topLevelStacks[key] = mutableStateListOf(key)
        } else {
            topLevelStacks.apply {
                remove(key)?.let {
                    put(key, it)
                }
            }
        }
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun removeLast() {
        val stack = topLevelStacks[topLevelKey]
        if (stack != null && stack.size > 1) {
            stack.removeLastOrNull()
            updateBackStack()
        } else if (topLevelStacks.size > 1) {
            topLevelStacks.remove(topLevelKey)
            topLevelKey = topLevelStacks.keys.last()
            updateBackStack()
        }
    }
}

@Composable
fun DevkitAppShell(modifier: Modifier = Modifier) {
    val topLevelBackStack = remember { TopLevelBackStack<Any>(DashboardDestination) }

    val view = LocalView.current
    val lightTheme = !isSystemInDarkTheme()
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val bars = WindowCompat.getInsetsController(window, view)
        bars.isAppearanceLightStatusBars = lightTheme && topLevelBackStack.topLevelKey != DashboardDestination
        bars.isAppearanceLightNavigationBars = lightTheme && topLevelBackStack.topLevelKey == PermissionsDestination
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (topLevelBackStack.topLevelKey != PermissionsDestination) {
                ConsoleBar(topLevelBackStack.topLevelKey) {
                    topLevelBackStack.addTopLevel(it)
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            onBack = { topLevelBackStack.removeLast() },
            entryProvider = { key ->
                when (key) {
                    is DashboardDestination -> NavEntry(key) {
                        DashboardScreen(
                            modifier = Modifier.padding(innerPadding),
                            onPermissions = { topLevelBackStack.addTopLevel(PermissionsDestination) },
                            onLogcat = { topLevelBackStack.addTopLevel(LogcatDestination) }
                        )
                    }
                    is LogcatDestination -> NavEntry(key) {
                        LogcatScreen(modifier = Modifier.padding(innerPadding))
                    }
                    is ToolsDestination -> NavEntry(key) {
                        ToolsScreen(modifier = Modifier.padding(innerPadding))
                    }
                    is PermissionsDestination -> NavEntry(key) {
                        PermissionsScreen(modifier = Modifier.padding(innerPadding))
                    }
                    else -> error("Unknown destination: $key")
                }
            }
        )
    }
}

@Preview(name = "Devkit App Shell Preview", showBackground = true)
@Composable
fun DevkitAppShellPreview() {
    DevkitTheme {
        DevkitAppShell()
    }
}
