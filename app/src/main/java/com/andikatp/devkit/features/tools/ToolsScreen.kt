package com.andikatp.devkit.features.tools

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.andikatp.devkit.core.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ToolsScreen(modifier: Modifier, onPermissions: () -> Unit, awake: Boolean, setAwake: (Boolean) -> Unit) {
    val context = LocalContext.current
    var active by rememberSaveable { mutableStateOf<String?>(null) }
    var link by remember { mutableStateOf("") }
    var linkResult by remember { mutableStateOf("") }
    fun settings(action: String) {
        val intent = Intent(action)
        if (action == Settings.ACTION_APPLICATION_DETAILS_SETTINGS) intent.data = Uri.parse("package:${context.packageName}")
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Settings page unavailable", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Android blocked this shortcut", Toast.LENGTH_SHORT).show()
        }
    }
    ConsoleGrid {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp, 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TabHeader(onPermissions)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Construction, null, Modifier.size(20.dp), cyan)
                Spacer(Modifier.width(10.dp))
                Mono("DEVELOPER TOOLS", 17, spacing = .6f)
            }
            ToolRow("Deep Link Tester", "Open a web link or custom app URI", Icons.Default.Link) { active = "link" }
            Row(Modifier.fillMaxWidth().panel(8).toggleable(awake, role = Role.Switch, onValueChange = setAwake)
                .padding(13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, null, Modifier.size(22.dp), cyan)
                Column(Modifier.weight(1f)) {
                    Mono("Stay Awake", 12, spacing = .45f)
                    Mono("Keep the screen on while DevKit is visible", 10, if (awake) cyan else muted, false, .4f, 3)
                }
                Switch(awake, onCheckedChange = null, colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xff0066ff), checkedThumbColor = Color.Black,
                    uncheckedTrackColor = navy, uncheckedThumbColor = muted, uncheckedBorderColor = Color.White))
            }
            Mono("DEVICE DIAGNOSTICS", 11, muted, spacing = 1f)
            ToolRow("Device Info", "Android, CPU, display, memory and storage", Icons.Default.PhoneAndroid) { active = "device" }
            ToolRow("Network Info", "Connection, IP addresses and DNS", Icons.Default.Wifi) { active = "network" }
            Mono("OFFLINE UTILITIES", 11, muted, spacing = 1f)
            LocalTool.entries.forEach { tool ->
                val icon = when (tool) {
                    LocalTool.DENSITY -> Icons.Default.Straighten
                    LocalTool.JSON -> Icons.Default.DataObject
                    LocalTool.BASE64 -> Icons.Default.Code
                    LocalTool.URL -> Icons.Default.Language
                    LocalTool.TIME -> Icons.Default.Schedule
                    LocalTool.UUIDS -> Icons.Default.Fingerprint
                }
                ToolRow(tool.title, tool.summary, icon) { active = tool.name }
            }
            Mono("ANDROID SETTINGS SHORTCUTS", 11, muted, spacing = 1f)
            ToolRow("Developer Options", "Open Android debugging and animation settings", Icons.Default.DeveloperMode, true) {
                settings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            }
            ToolRow("Display", "Open brightness and screen timeout settings", Icons.Default.BrightnessMedium, true) {
                settings(Settings.ACTION_DISPLAY_SETTINGS)
            }
            ToolRow("Text & display size", "Open Android font and display options", Icons.Default.TextFields, true) {
                settings(if (android.os.Build.VERSION.SDK_INT >= 33) "android.settings.TEXT_READING_SETTINGS" else Settings.ACTION_DISPLAY_SETTINGS)
            }
            ToolRow("App Info", "Open DevKit permissions and storage", Icons.Default.Info, true) {
                settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            }
        }
    }
    active?.let { id ->
        val tool = LocalTool.entries.firstOrNull { it.name == id }
        val title = when (id) {
            "link" -> "Deep Link Tester"
            "network" -> "Network Info"
            "device" -> "Device Info"
            else -> tool?.title.orEmpty()
        }
        Dialog(onDismissRequest = { active = null }) {
            Column(Modifier.fillMaxWidth().heightIn(max = 620.dp).panel(12).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Mono(title, 16, lines = 2) }
                    Icon(Icons.Default.Close, "Close", Modifier.size(36.dp).clickable { active = null }.padding(6.dp), muted)
                }
                when {
                    id == "link" -> {
                        ToolInput(link, "https://example.com or myapp://item/42") { link = it; linkResult = "" }
                        Mono("Android chooses the destination. Only open links you trust.", 11, muted, false, lines = 4)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Action("CLEAR") { link = ""; linkResult = "" }
                            Action("OPEN LINK") { linkResult = openDeepLink(context, link) }
                        }
                        if (linkResult.isNotBlank()) Mono(linkResult, 12, cyan, lines = 6)
                    }
                    tool != null -> Utility(tool)
                    else -> {
                        var report by remember { mutableStateOf("") }
                        var generation by remember { mutableIntStateOf(0) }
                        LaunchedEffect(generation) {
                            report = withContext(Dispatchers.IO) {
                                if (id == "network") networkReport(context) else deviceReport(context)
                            }
                        }
                        Output(report)
                        Action("REFRESH") { generation++ }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolRow(title: String, summary: String, icon: ImageVector, external: Boolean = false, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().panel(8).clickable(onClick = open).padding(13.dp).heightIn(min = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(22.dp), cyan)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Mono(title, 12, spacing = .45f, lines = 2)
            Mono(summary, 10, muted, false, .4f, 3)
        }
        Icon(if (external) Icons.Default.OpenInNew else Icons.Default.ChevronRight, null, Modifier.size(18.dp), muted)
    }
}

@Composable
private fun ToolInput(value: String, hint: String, change: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= 32768) change(it) }, Modifier.fillMaxWidth(),
        placeholder = { Mono(hint, 11, muted, false, lines = 4) },
        textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 13.sp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = cyan, unfocusedBorderColor = borderBlue, cursorColor = cyan),
        maxLines = 6)
}

@Composable
private fun Action(label: String, click: () -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    Box(Modifier.panel(6, navy, cyan).clickable { keyboard?.hide(); click() }.padding(12.dp, 13.dp)) {
        Mono(label, 11, cyan)
    }
}

@Composable
private fun Output(value: String) {
    val clipboard = LocalClipboardManager.current
    SelectionContainer {
        Box(Modifier.fillMaxWidth().panel(6, ink).padding(10.dp)) {
            Mono(value.take(4096), 12, Color.White, false, lines = Int.MAX_VALUE)
        }
    }
    if (value.length > 4096) Mono("Preview truncated. Copy for full text.", 10, muted, lines = 2)
    Action("COPY") { clipboard.setText(AnnotatedString(value)) }
}

@Composable
private fun Utility(tool: LocalTool) {
    var text by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun edit(value: String) {
        job?.cancel()
        text = value
        output = ""
        error = ""
    }
    fun run(reverse: Boolean) {
        job?.cancel()
        val input = text
        job = scope.launch {
            val result = withContext(Dispatchers.Default) { runCatching { tool.transform(input, reverse, density) } }
            output = result.getOrDefault("")
            error = if (result.isFailure) "Invalid input. Check the value and selected operation." else ""
        }
    }
    if (tool != LocalTool.UUIDS) {
        ToolInput(text, tool.example, ::edit)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Action(if (tool == LocalTool.TIME) "NOW" else "EXAMPLE") {
                edit(if (tool == LocalTool.TIME) (System.currentTimeMillis() / 1000).toString() else tool.example)
            }
            Action("CLEAR") { edit("") }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Action(tool.primary) { run(false) }
        if (tool.secondary.isNotEmpty()) Action(tool.secondary) { run(true) }
    }
    if (error.isNotBlank()) Mono(error, 12, amber, lines = 4)
    if (output.isNotEmpty()) Output(output)
}
