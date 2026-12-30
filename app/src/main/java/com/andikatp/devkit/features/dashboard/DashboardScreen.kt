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

private val cyan = Color(0xff00e5ff)
private val amber = Color(0xfffbbf24)
private val muted = Color(0xff94a3b8)
private val borderBlue = Color(0xff003b8f)
private val card = Color(0xff0e1935)
private val ink = Color(0xff050a1a)
private val navy = Color(0xff080f24)

@Composable
private fun Mono(
    text: String, size: Int, color: Color = Color.White, bold: Boolean = true,
    spacing: Float = 0f, lines: Int = 1, glow: Boolean = false
) {
    Text(text, maxLines = lines, overflow = TextOverflow.Ellipsis, style = TextStyle(
        fontFamily = FontFamily.Monospace, fontSize = (if (size == 12) 11.9f else size.toFloat()).sp, color = color,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        letterSpacing = spacing.sp, lineHeight = (size * 1.35f).sp,
        shadow = if (glow) Shadow(color, blurRadius = 10f) else null
    ))
}

@Composable
internal fun ConsoleBar(selected: Any, navigate: (DevkitDestination) -> Unit) {
    Row(Modifier.fillMaxWidth().height(59.dp).background(navy).drawBehind {
        drawLine(borderBlue, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
    }, horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
        listOf(
            Triple(DashboardDestination, Icons.Default.GridView, "HOME"),
            Triple(LogcatDestination, Icons.Default.Terminal, "LOGCAT"),
            Triple(ToolsDestination, Icons.Default.Construction, "TOOLS")
        ).forEach { (destination, icon, title) ->
            val active = selected == destination
            val tint = if (active) cyan else muted
            Column(Modifier.semantics { this.selected = active }.clickable(role = Role.Tab) { navigate(destination) }.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(icon, null, Modifier.offset(y = (-1.5).dp).size(22.dp), tint)
                Mono(title, 10, tint, spacing = .5f)
                Box(Modifier.size(16.dp, 2.dp).background(if (active) cyan else Color.Transparent))
            }
        }
    }
}

private fun Modifier.panel(radius: Int, tint: Color = card, edge: Color = borderBlue) =
    clip(RoundedCornerShape(radius.dp)).background(tint).border(1.dp, edge, RoundedCornerShape(radius.dp))

private fun Modifier.halo(radius: Int, tint: Color) = drawBehind {
    for (i in 1..16) {
        drawRoundRect(tint.copy(alpha = .063f * (17 - i) / 16), cornerRadius = CornerRadius(radius.dp.toPx()),
            style = Stroke((i * (if (radius == 12) 1.8f else 1.35f)).dp.toPx()))
    }
}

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
private fun Badge(text: String, warning: Boolean) {
    Box(Modifier.panel(4, if (warning) amber.copy(.15f) else Color(0xff111e42),
        if (warning) amber.copy(.4f) else borderBlue).padding(horizontal = 9.dp, vertical = 3.dp)) {
        Mono(text, 10, if (warning) amber else cyan, spacing = .5f)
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
    Box(Modifier.fillMaxSize().background(ink).drawBehind {
        val step = 16.dp.toPx()
        val grid = cyan.copy(alpha = .02f)
        var x = size.width / 2 % step
        while (x < size.width) {
            for (width in listOf(1.5f, 2.5f)) {
                drawLine(grid, Offset(x, 0f), Offset(x, size.height), width.dp.toPx())
            }
            x += step
        }
        var y = 3.dp.toPx()
        while (y < size.height) {
            for (width in listOf(1.5f, 2.5f)) {
                drawLine(grid, Offset(0f, y), Offset(size.width, y), width.dp.toPx())
            }
            y += step
        }
    }) {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(28.5.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically) {
                    Mono("DEV", 28, spacing = -1f)
                    Mono("KIT", 28, cyan, glow = true)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Star, "Rate DevKit", Modifier.size(32.dp).clickable {
                        launch(Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")))
                    }.padding(4.dp), amber)
                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.halo(4, amber).clickable(onClick = onPermissions)) { Badge("⚠   SETUP REQUIRED", true) }
                }
                Row(Modifier.offset(y = (-1.5).dp).clickable(onClickLabel = "Device diagnostics") { viewModel.refreshDeviceInfo(); details = true }) {
                    Mono("${Build.BRAND.uppercase()} • ${Build.MODEL.uppercase()} • SDK ${Build.VERSION.SDK_INT} • ", 11, Color.LightGray, false, .62f)
                    Mono(network.ipAddress, 11, cyan, false, .62f)
                }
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
