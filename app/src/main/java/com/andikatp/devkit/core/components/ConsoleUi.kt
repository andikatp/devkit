package com.andikatp.devkit.core.components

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andikatp.devkit.core.navigation.*

internal val cyan = Color(0xff00e5ff)
internal val amber = Color(0xfffbbf24)
internal val muted = Color(0xff94a3b8)
internal val borderBlue = Color(0xff003b8f)
internal val card = Color(0xff0e1935)
internal val ink = Color(0xff050a1a)
internal val navy = Color(0xff080f24)

@Composable
internal fun Mono(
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

internal fun Modifier.panel(radius: Int, tint: Color = card, edge: Color = borderBlue) =
    clip(RoundedCornerShape(radius.dp)).background(tint).border(1.dp, edge, RoundedCornerShape(radius.dp))

internal fun Modifier.halo(radius: Int, tint: Color) = drawBehind {
    for (i in 1..16) {
        drawRoundRect(tint.copy(alpha = .063f * (17 - i) / 16), cornerRadius = CornerRadius(radius.dp.toPx()),
            style = Stroke((i * (if (radius == 12) 1.8f else 1.35f)).dp.toPx()))
    }
}

@Composable
internal fun Badge(text: String, warning: Boolean) {
    Box(Modifier.panel(4, if (warning) amber.copy(.15f) else Color(0xff111e42),
        if (warning) amber.copy(.4f) else borderBlue).padding(horizontal = 9.dp, vertical = 3.dp)) {
        Mono(text, 10, if (warning) amber else cyan, spacing = .5f)
    }
}

@Composable
internal fun ConsoleGrid(content: @Composable () -> Unit) {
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
        content()
    }
}

@Composable
internal fun hasDirectAccess(): Boolean {
    val context = LocalContext.current
    fun granted() = context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    var direct by remember { mutableStateOf(granted()) }
    LifecycleResumeEffect(Unit) {
        direct = granted()
        onPauseOrDispose {}
    }
    return direct
}

@Composable
internal fun ConsoleHeader(ip: String, onPermissions: () -> Unit, onDetails: () -> Unit) {
    val context = LocalContext.current
    val direct = hasDirectAccess()
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically) {
            Mono("DEV", 28, spacing = -1f)
            Mono("KIT", 28, cyan, glow = true)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.Star, "Rate DevKit", Modifier.size(32.dp).clickable {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")))
                } catch (_: android.content.ActivityNotFoundException) {
                    android.widget.Toast.makeText(context, "No browser available", android.widget.Toast.LENGTH_SHORT).show()
                }
            }.padding(4.dp), amber)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.halo(4, if (direct) cyan else amber).clickable(onClick = onPermissions)) {
                Badge(if (direct) "⚡ ADB GRANTED" else "⚠   SETUP REQUIRED", !direct)
            }
        }
        Row(Modifier.offset(y = (-1.5).dp).clickable(onClickLabel = "Device diagnostics") { onDetails() }) {
            Mono("${Build.BRAND.uppercase()} • ${Build.MODEL.uppercase()} • SDK ${Build.VERSION.SDK_INT} • ", 11, Color.LightGray, false, .62f)
            Mono(ip, 11, cyan, false, .62f)
        }
    }
}

@Composable
internal fun TabHeader(onPermissions: () -> Unit) {
    val model = viewModel<com.andikatp.devkit.features.dashboard.DashboardViewModel>()
    val network by model.networkInfo.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ConsoleHeader(network.ipAddress, onPermissions) {
        context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
    }
}
