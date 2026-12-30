package com.andikatp.devkit.features.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andikatp.devkit.core.navigation.*

import com.andikatp.devkit.core.components.*

@Composable
private fun Section(number: String, title: String, tag: String?, warning: Boolean = false,
                    content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth().height(21.dp), verticalAlignment = Alignment.CenterVertically) {
            Mono("$number ", 12, cyan, spacing = .85f)
            Mono(title, 12, muted, spacing = 1f)
            Spacer(Modifier.weight(1f))
            if (tag != null) Badge(tag, warning)
        }
        content()
    }
}

@Composable
private fun StateRow(title: String, icon: ImageVector, enabled: Boolean, toggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(48.dp).clickable(onClick = toggle),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, Modifier.size(22.dp), cyan)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Mono(title, 12, spacing = .5f)
            Mono(if (enabled) "On" else "Off", 10, if (enabled) cyan else muted, enabled)
        }
        Box(Modifier.padding(end = 4.dp).size(52.dp, 32.dp).clip(RoundedCornerShape(50))
            .background(if (enabled) Color(0xff0066ff) else navy)
            .border(2.dp, if (enabled) Color.Transparent else Color.White, RoundedCornerShape(50))
            .padding(horizontal = if (enabled) 4.dp else 8.dp),
            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(if (enabled) 24.dp else 16.dp)
                .background(if (enabled) Color.Black else Color(0xff475569), RoundedCornerShape(50)))
        }
    }
}

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(),
    onPermissions: () -> Unit = {},
    onLogcat: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val network by viewModel.networkInfo.collectAsStateWithLifecycle()
    val ping by viewModel.pingState.collectAsStateWithLifecycle()
    val keys = listOf(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, Settings.Global.ADB_ENABLED, "adb_wifi_enabled")
    var states by remember { mutableStateOf(listOf(false, false, false)) }
    fun refresh() {
        states = keys.map { Settings.Global.getInt(context.contentResolver, it, 0) == 1 ||
            (it == keys.first() && Settings.Secure.getInt(context.contentResolver, it, 0) == 1) }
    }
    LifecycleResumeEffect(Unit) {
        refresh()
        viewModel.refreshNetworkInfo()
        onPauseOrDispose {}
    }
    val command = "adb connect ${network.ipAddress}:5555"
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(2000)
            copied = false
        }
    }
    val copy = {
        clipboard.setText(AnnotatedString(command))
        copied = true
    }
    fun launch(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            android.widget.Toast.makeText(context, "No app available", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    val settings = { launch(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
    var details by remember { mutableStateOf(false) }
    if (details) {
        val device by viewModel.deviceInfo.collectAsStateWithLifecycle()
        var host by remember { mutableStateOf(ping.targetHost) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { details = false },
            containerColor = card,
            title = { Mono("DEVICE DIAGNOSTICS", 16) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Mono("Battery ${device.batteryLevel}% • Uptime ${device.uptimeFormatted}", 12)
                    Mono("${network.connectionType} • ${network.ssid}", 12, muted)
                    Mono("Connect via USB, run adb tcpip 5555, then disconnect USB and run $command", 12, lines = 5)
                    androidx.compose.material3.TextButton(onClick = { launch(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }) {
                        Mono("WIRELESS SETTINGS", 12, cyan)
                    }
                    androidx.compose.material3.TextField(value = host, onValueChange = { host = it }, singleLine = true)
                    androidx.compose.material3.TextButton(onClick = { viewModel.runPing(host) }, enabled = !ping.isRunning) {
                        Mono("PING", 12, cyan)
                    }
                    ping.history.forEach { Mono(it, 11, muted, lines = 3) }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { details = false }) { Mono("CLOSE", 12, cyan) }
            }
        )
    }
    ConsoleGrid {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(28.5.dp)) {
            ConsoleHeader(network.ipAddress, onPermissions) {
                viewModel.refreshDeviceInfo()
                details = true
            }
            Section("01", "QUICK ACTIONS", "SHORTCUTS") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    @Composable fun Action(label: String, icon: ImageVector, tint: Color, click: () -> Unit) {
                        Row(Modifier.weight(1f).height(38.dp).panel(6).clickable(onClick = click).padding(horizontal = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (label == "ADB CONNECT") Mono(">_", 12, tint)
                            else Icon(icon, null, Modifier.size(16.dp), tint)
                            Mono(label, 10, spacing = .5f)
                        }
                    }
                    Action("DEV MODE", Icons.Default.ToggleOn, cyan, settings)
                    Action("ADB CONNECT", Icons.Default.Terminal, cyan, copy)
                    Action("LOGCAT", Icons.Default.ListAlt, Color(0xff34d399), onLogcat)
                    Action("PING", Icons.Default.Bolt, amber) { if (!ping.isRunning) viewModel.runPing(ping.targetHost) }
                }
                if (ping.isRunning || ping.history.isNotEmpty()) Mono(ping.status, 12, cyan)
            }
            Section("02", "STATE", "SHORTCUT MODE", true) {
                Column(Modifier.fillMaxWidth().halo(12, Color(0xff00aaff)).panel(12).padding(start = 17.dp, end = 17.dp, top = 17.dp, bottom = 20.dp)) {
                    val titles = listOf("DEVELOPER OPTIONS", "USB DEBUGGING", "WIRELESS DEBUGGING")
                    val icons = listOf(Icons.Default.Code, Icons.Default.Usb, Icons.Default.WifiTethering)
                    titles.forEachIndexed { index, title ->
                        StateRow(title, icons[index], states[index], settings)
                        Box(Modifier.height(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(borderBlue))
                        }
                    }
                    Mono("⚡ Opens system page via INTENT SHORTCUT", 11, muted, false, .5f, lines = 2)
                }
            }
            Section("03", "CONNECT", "ADB") {
                Column(Modifier.fillMaxWidth().halo(8, Color(0xff00aaff)).panel(8).padding(15.dp, 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Mono("RUN THIS ON YOUR COMPUTER", 10, muted, spacing = .5f)
                    Row(Modifier.fillMaxWidth().panel(6, ink).clickable(onClick = copy).padding(13.dp, 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { Mono(command, 11, cyan, spacing = .4f) }
                        Row(Modifier.panel(4, Color(0xff00265d)).padding(9.dp, 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.ContentCopy, null, Modifier.size(12.dp), cyan)
                            Mono(if (copied) "COPIED" else "COPY", 10, spacing = .5f)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, Modifier.size(12.dp), cyan)
                        Mono("Default port 5555. Check the port in Wireless debugging.", 11, muted, false, .5f, lines = 2)
                    }
                }
            }
        }
    }
}
