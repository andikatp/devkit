package com.andikatp.devkit.features.dashboard

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.window.Dialog
import com.andikatp.devkit.core.components.*

private enum class GuidePage(val label: String) {
    PAIR("PAIR"), CONNECT("CONNECT"), HELP("HELP")
}

@Composable
internal fun WirelessSetup(enabled: Boolean, dismiss: () -> Unit) {
    val context = LocalContext.current
    var page by rememberSaveable { mutableStateOf(GuidePage.PAIR) }
    var qr by rememberSaveable { mutableStateOf(true) }
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    Dialog(onDismissRequest = dismiss) {
        Column(Modifier.fillMaxWidth().panel(14, navy).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Mono("WIRELESS DEBUGGING", 16, lines = 2) }
                Icon(Icons.Default.Close, "Close", Modifier.size(36.dp).clickable(onClick = dismiss).padding(6.dp), muted)
            }
            if (supported) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GuidePage.entries.forEach { tab ->
                        Box(Modifier.weight(1f).height(42.dp).panel(6, if (tab == page) cyan else card)
                            .clickable { page = tab }, contentAlignment = Alignment.Center) {
                            Mono(tab.label, 11, if (tab == page) ink else muted)
                        }
                    }
                }
            }
            key(page, qr) {
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!supported) {
                        Note("Android 11 or later is required for wireless pairing. Use a USB data cable and authorize only a computer you trust.")
                    } else when (page) {
                        GuidePage.PAIR -> {
                            Note("Use the same trusted Wi-Fi on both devices. If this computer is already paired, choose CONNECT.")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(true, false).forEach { useQr ->
                                    Box(Modifier.weight(1f).height(40.dp).panel(6, ink, if (qr == useQr) cyan else borderBlue)
                                        .clickable { qr = useQr }, contentAlignment = Alignment.Center) {
                                        Mono(if (useQr) "STUDIO QR" else "TERMINAL", 11, if (qr == useQr) cyan else muted)
                                    }
                                }
                            }
                            if (qr) {
                                Note("1  In Android Studio’s device menu, select Pair Devices Using Wi-Fi and show the QR code.")
                                Note("2  On the phone, open Developer options → Wireless debugging. Turn it on and select Pair device with QR code.")
                                Note("3  Scan Studio’s QR code. Select the phone in Studio once it appears.")
                            } else {
                                Note("1  Prepare a terminal with Android SDK Platform-Tools on your computer.")
                                Note("2  On the phone, open Wireless debugging → Pair device with pairing code. Keep that dialog open.")
                                CommandHint("adb pair IP:PAIRING_PORT")
                                Note("3  Replace IP and port with the values in the dialog. Enter the current code only at the computer’s prompt.")
                            }
                            Note("Pairing details are temporary. Leaving the dialog can invalidate them.", amber)
                        }
                        GuidePage.CONNECT -> {
                            Note("1  Check whether Android already connected your paired computer.")
                            CommandHint("adb devices -l")
                            Note("If the phone is listed as device, you’re done.")
                            Note("2  Otherwise open Developer options → Wireless debugging. Read IP address & port from the main page.")
                            Note("Use the connection port, not the pairing port or code.", amber)
                            ConnectCommand()
                            Note("3  Check adb devices -l again. If the computer is missing under Paired devices, pair it first.")
                        }
                        GuidePage.HELP -> {
                            Mono("CODE CHANGED", 12, cyan)
                            Note("Discard the previous code and pairing port. Leave the new dialog open, or pair using Studio’s QR code.")
                            Mono("CONNECTION REFUSED", 12, cyan)
                            Note("Recheck the main Wireless debugging port after a restart or network change. The paired computer can stay trusted even when this port changes.")
                            Mono("DEVICE MISSING", 12, cyan)
                            Note("Update Platform-Tools. Guest networks may isolate devices. Try a trusted network or USB.")
                            Mono("FINISHED?", 12, cyan)
                            Note("Turn off Wireless debugging. To remove trust, tap the computer under Paired devices and select Forget.")
                        }
                    }
                }
            }
            if (supported) Mono(if (enabled) "Wireless debugging on" else "Check Wireless debugging in Settings", 11, muted, lines = 2)
            Box(Modifier.fillMaxWidth().height(46.dp).panel(6, cyan).clickable {
                try {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "Open Developer options in Settings", Toast.LENGTH_LONG).show()
                }
            }, contentAlignment = Alignment.Center) { Mono("OPEN DEVELOPER OPTIONS", 12, ink) }
        }
    }
}

@Composable
private fun Note(message: String, color: Color = Color.White) =
    Mono(message, 12, color, false, lines = Int.MAX_VALUE)

@Composable
private fun CommandHint(command: String) {
    Box(Modifier.fillMaxWidth().panel(6, ink).padding(10.dp)) {
        Mono(command, 12, cyan, lines = 3)
    }
}

// Android shows a numeric endpoint. Never interpolate unrestricted text into a shell command.
private fun endpoint(text: String): String? {
    val host = text.substringBeforeLast(':', "")
    val port = text.substringAfterLast(':')
    if (port.length !in 1..5 || port.any { it !in '0'..'9' } || port.toInt() !in 1..65535) return null
    if (host.startsWith('[') && host.endsWith(']')) {
        val literal = host.drop(1).dropLast(1)
        if (Build.VERSION.SDK_INT < 29 || ':' !in literal ||
            !literal.matches(Regex("[a-fA-F0-9:.]+")) || !android.net.InetAddresses.isNumericAddress(literal)) return null
    } else {
        val octets = host.split('.')
        if (octets.size != 4 || octets.any {
                it.length !in 1..3 || it.any { c -> c !in '0'..'9' } ||
                    (it.length > 1 && it.startsWith('0')) || it.toInt() > 255
            }) return null
    }
    return "$host:${port.toInt()}"
}

@Composable
private fun ConnectCommand() {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    var address by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        onPauseOrDispose {
            address = ""
            copied = false
        }
    }
    val target = endpoint(address)
    OutlinedTextField(
        value = address,
        onValueChange = {
            if (it.length <= 64 && it.all { c -> c in "0123456789abcdefABCDEF.:[]" }) {
                address = it
                copied = false
            }
        },
        label = { Mono("IP address & port", 12, cyan) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = cyan, unfocusedBorderColor = borderBlue, cursorColor = cyan)
    )
    if (target == null) {
        CommandHint("adb connect IP:CONNECT_PORT")
        if (address.isNotEmpty()) Note("Enter the IP and port together, as shown in Settings.", amber)
    } else {
        Column(Modifier.fillMaxWidth().panel(6, ink, cyan).clickable {
            keyboard?.hide()
            context.copyPrivateText("adb connect $target")
            copied = true
        }.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Mono("adb connect $target", 12, cyan, lines = 4)
            Mono(if (copied) "COPIED" else "COPY COMMAND", 11)
        }
    }
}
