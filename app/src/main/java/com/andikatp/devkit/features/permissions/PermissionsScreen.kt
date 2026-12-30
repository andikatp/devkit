package com.andikatp.devkit.features.permissions

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andikatp.devkit.core.components.*
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun PermissionsScreen(onClose: () -> Unit, model: PermissionsViewModel = viewModel()) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var advanced by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    fun refresh() {
        revision++
        model.refreshPermissions()
    }
    LifecycleResumeEffect(Unit) {
        refresh()
        onPauseOrDispose {}
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh() }
    val direct = state.permissions.any { it.isPrivileged && it.isGranted }
    fun back() { if (advanced) advanced = false else onClose() }
    BackHandler { back() }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(.55f)).clickable(onClick = onClose)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.9f).align(Alignment.BottomCenter)
            .background(ink, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .border(1.dp, borderBlue, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .clickable(interactionSource = null, indication = null) {}
            .navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).panel(8, navy).clickable { back() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowBack, "Back", Modifier.size(18.dp), Color.White)
                }
                Box(Modifier.panel(18, navy).padding(14.dp, 5.dp)) {
                    Mono(if (advanced) "2 of 2" else "1 of 2", 11, muted, false)
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).background(card)) {
                Box(Modifier.fillMaxWidth(if (advanced) 1f else .5f).fillMaxHeight().halo(2, cyan).background(cyan))
            }
            Spacer(Modifier.height(16.dp))
            key(advanced) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            Mono(if (advanced) "STEP 2 OF 2 • ADVANCED ACCESS" else "STEP 1 OF 2 • BASIC ACCESS", 12, cyan, spacing = 1f, lines = 2)
                        }
                        if (advanced) Box(Modifier.panel(4, navy).padding(8.dp, 3.dp)) { Mono("Optional • Power Users", 10, muted, false) }
                    }
                    Spacer(Modifier.height(9.dp))
                    Mono(if (advanced) "Enable Direct Mode" else "Setup Permissions", 24, lines = 2)
                    Spacer(Modifier.height(9.dp))
                    Mono(if (advanced) "Direct Mode allows DevKit to toggle Developer Options, USB, and Wireless Debugging without leaving the app or opening system settings."
                        else "DevKit requires local network and notification access to detect your device and stream wireless debug logs.",
                        12, muted, false, .55f, 6)
                    Spacer(Modifier.height(24.dp))
                    if (!advanced) {
                        val modern = Build.VERSION.SDK_INT >= 33
                        val nearby = if (modern) Manifest.permission.NEARBY_WIFI_DEVICES else Manifest.permission.ACCESS_FINE_LOCATION
                        val granted = remember(revision) { context.checkSelfPermission(nearby) == android.content.pm.PackageManager.PERMISSION_GRANTED }
                        AccessCard("Nearby Wi-Fi & Devices", "Allows discovering dynamic wireless ADB ports on your local Wi-Fi automatically.", "Required for pairing", Icons.Default.WifiTethering, 178, granted) {
                            request.launch(if (modern) arrayOf(nearby) else arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, nearby))
                        }
                        Spacer(Modifier.height(20.dp))
                        AccessCard("Notifications", "Shows the app status in your notification bar for quick toggles and updates.", "Status bar telemetry",
                            Icons.Default.NotificationsNone, 162, !modern || state.permissions.any { it.id == Manifest.permission.POST_NOTIFICATIONS && it.isGranted }) {
                            if (modern) request.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                        }
                        Spacer(Modifier.height(20.dp))
                        Column(Modifier.fillMaxWidth().panel(8, navy).clickable { expanded = !expanded }.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.Info, null, Modifier.size(16.dp), muted)
                                Box(Modifier.weight(1f)) { Mono("Location permission on Android 10-12", 12, spacing = .85f, lines = 2) }
                                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, Modifier.size(18.dp), muted)
                            }
                            if (expanded) Mono("Android 10–12 requires location permission to discover nearby Wi-Fi devices.", 11, muted, false, lines = 5)
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Mono("☷  PREREQUISITE CHECKLIST", 12, cyan)
                            HorizontalRule()
                            Step(1, "Enable USB Debugging manually on your device")
                            Box(Modifier.padding(start = 34.dp).panel(5, navy).clickable {
                                try { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                                catch (_: android.content.ActivityNotFoundException) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                            }.padding(10.dp)) { Mono("↗ Open Developer Settings", 12, cyan) }
                            Step(2, "Connect phone to computer via USB and tap \"Always allow from this computer\" on the system RSA prompt.")
                            Step(3, "Run the setup command in your terminal below.")
                        }
                        Spacer(Modifier.height(20.dp))
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Mono("▣  One-Time Setup Command", 14)
                            Mono("Run this command in your PC terminal:", 10, muted, false, lines = 2)
                            Column(Modifier.fillMaxWidth().panel(6, ink).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Mono(state.adbCommand, 11, cyan, lines = 4)
                                Box(Modifier.align(Alignment.End).panel(5, borderBlue).clickable {
                                    clipboard.setText(AnnotatedString(state.adbCommand))
                                }.padding(9.dp)) { Mono("⧉ Copy Command", 11) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(48.dp).panel(8, if (advanced) navy else cyan, if (advanced) borderBlue else cyan)
                .clickable { if (!advanced) advanced = true else if (direct) onClose() else confirm = true },
                contentAlignment = Alignment.Center) {
                Mono(if (!advanced) "Continue to Step 2 →" else if (direct) "Open Console →" else "Skip & Open Console →", 15, if (advanced) cyan else Color.Black)
            }
        }
    }
    if (confirm) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirm = false }, containerColor = card,
        title = { Mono("Skip Direct Mode?", 18) },
        text = { Mono("DevKit will run in shortcut mode. Toggles open system settings until Direct Mode is granted via ADB.", 12, muted, false, lines = 8) },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirm = false }) { Mono("Go Back", 12, muted) } },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onClose) { Mono("Proceed", 12, cyan) } }
    )
}

@Composable
private fun HorizontalRule() = Box(Modifier.fillMaxWidth().height(1.dp).background(navy))

@Composable
private fun Step(number: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(22.dp).panel(11, navy), contentAlignment = Alignment.Center) { Mono(number.toString(), 11, cyan) }
        Mono(text, 12, Color.White, false, .45f, 6)
    }
}

@Composable
private fun AccessCard(title: String, description: String, footer: String, icon: ImageVector, minimumHeight: Int, granted: Boolean, allow: () -> Unit) {
    Column(Modifier.fillMaxWidth().panel(12).heightIn(min = minimumHeight.dp).padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).panel(8, Color(0xff11203c)), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), cyan)
            }
            Column(Modifier.heightIn(min = (minimumHeight - 99).dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Mono(title, 14, spacing = .3f, lines = 2)
                Mono(description, 11, muted, false, .5f, 6)
            }
        }
        HorizontalRule()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { Mono(footer, 11, muted, false, lines = 2) }
            Box(Modifier.height(40.dp).panel(6, cyan, cyan).clickable(enabled = !granted, onClick = allow).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center) { Mono(if (granted) "Granted" else "Allow", 12, ink) }
        }
    }
}
