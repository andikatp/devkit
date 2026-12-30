package com.andikatp.devkit.features.permissions

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.TextButton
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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun PermissionsScreen(onClose: () -> Unit, model: PermissionsViewModel = viewModel()) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var advanced by rememberSaveable { mutableStateOf(false) }
    var guide by rememberSaveable { mutableStateOf(false) }
    if (guide) com.andikatp.devkit.features.dashboard.WirelessSetup(
        enabled = Settings.Global.getInt(context.contentResolver, "adb_wifi_enabled", 0) == 1,
        dismiss = { guide = false }
    )
    LifecycleResumeEffect(Unit) {
        model.refreshPermissions()
        onPauseOrDispose {}
    }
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
                            Mono(if (advanced) "STEP 2 OF 2 • ADVANCED ACCESS" else "STEP 1 OF 2 • SETUP", 12, cyan, spacing = 1f, lines = 2)
                        }
                        if (advanced) Box(Modifier.panel(4, navy).padding(8.dp, 3.dp)) { Mono("Optional • Power Users", 10, muted, false) }
                    }
                    Spacer(Modifier.height(9.dp))
                    Mono(if (advanced) "Enable Direct Mode" else "Choose your setup", 24, lines = 2)
                    Spacer(Modifier.height(9.dp))
                    Mono(if (advanced) "Direct Mode allows DevKit to toggle Developer Options, USB, and Wireless Debugging without leaving the app or opening system settings."
                        else "Wireless pairing happens in Android Settings. You can use DevKit without granting direct access.",
                        12, muted, false, .55f, 6)
                    Spacer(Modifier.height(24.dp))
                    if (!advanced) {
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Mono("WIRELESS DEBUGGING", 13, cyan)
                            Mono("Pair a trusted computer with Android Studio or a terminal. DevKit never needs your pairing code.", 12, muted, false, lines = 6)
                            Box(Modifier.fillMaxWidth().panel(6, navy, cyan).clickable { guide = true }.padding(14.dp)) {
                                Mono("OPEN WIRELESS GUIDE →", 12, cyan)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Mono("OPTIONAL DIRECT MODE", 13, amber)
                            Mono("This grants broad Android settings access. It is only needed to change debugging switches inside DevKit. Skip it on shared or managed devices.", 12, muted, false, lines = 10)
                        }
                        TextButton(onClick = onClose) { Mono("RETURN TO CONSOLE", 12, cyan) }
                    } else {
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Mono("☷  PREREQUISITE CHECKLIST", 12, cyan)
                            HorizontalRule()
                            Step(1, "Enable USB Debugging manually on your device")
                            Box(Modifier.padding(start = 34.dp).panel(5, navy).clickable {
                                try { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                                catch (_: android.content.ActivityNotFoundException) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                            }.padding(10.dp)) { Mono("↗ Open Developer Settings", 12, cyan) }
                            Step(2, "Connect by USB and approve only your own computer. Leave permanent trust off on shared machines.")
                            Step(3, "Run the setup command in your terminal below.")
                        }
                        Spacer(Modifier.height(20.dp))
                        Column(Modifier.fillMaxWidth().panel(10).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Mono(if (direct) "Revoke Direct Mode" else "One-Time Setup Command", 14)
                            val command = if (direct) state.adbCommand.replace("pm grant", "pm revoke") else state.adbCommand
                            Mono("Run this command in your PC terminal:", 10, muted, false, lines = 2)
                            Column(Modifier.fillMaxWidth().panel(6, ink).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Mono(command, 11, cyan, lines = 4)
                                Box(Modifier.align(Alignment.End).panel(5, borderBlue).clickable {
                                    clipboard.setText(AnnotatedString(command))
                                }.padding(9.dp)) { Mono("⧉ Copy Command", 11) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(48.dp).panel(8, if (advanced) navy else cyan, if (advanced) borderBlue else cyan)
                .clickable { if (!advanced) advanced = true else onClose() },
                contentAlignment = Alignment.Center) {
                Mono(if (!advanced) "Review Direct Mode →" else if (direct) "Open Console →" else "Skip & Open Console →", 15, if (advanced) cyan else Color.Black)
            }
        }
    }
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
