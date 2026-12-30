package com.andikatp.devkit.features.logcat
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
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.vector.ImageVector

private fun LogLevel.tint() = when (this) {
    LogLevel.VERBOSE -> Color.White
    LogLevel.DEBUG -> cyan
    LogLevel.INFO -> Color(0xff34d399)
    LogLevel.WARNING -> amber
    LogLevel.ERROR -> Color(0xffef4444)
}

@Composable
fun LogcatScreen(modifier: Modifier, onPermissions: () -> Unit = {}, viewModel: LogcatViewModel = viewModel()) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val level by viewModel.selectedLevel.collectAsStateWithLifecycle()
    val paused by viewModel.isPaused.collectAsStateWithLifecycle()
    val follow by viewModel.autoScroll.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val list = rememberLazyListState()
    LaunchedEffect(logs.lastOrNull()?.id, follow) {
        if (follow && logs.isNotEmpty()) list.scrollToItem(logs.lastIndex)
    }
    ConsoleGrid {
        Column(modifier.fillMaxSize().imePadding().padding(16.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TabHeader(onPermissions)
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Mono(">_", 14, cyan)
                Spacer(Modifier.width(12.dp))
                Mono("LOGCAT", 14)
                Mono(if (paused) " ● PAUSED" else " ● LIVE", 10, if (paused) amber else Color(0xff34d399))
                Spacer(Modifier.weight(1f))
                @Composable fun Action(icon: ImageVector, label: String, tint: Color, action: () -> Unit) {
                    Box(Modifier.size(48.dp).clickable(onClick = action), contentAlignment = Alignment.Center) {
                        Icon(icon, label, Modifier.size(18.dp), tint)
                    }
                }
                Action(if (paused) Icons.Default.PlayArrow else Icons.Default.Pause, "Pause or resume", cyan, viewModel::togglePause)
                Action(Icons.Default.ArrowDownward, "Auto-scroll", if (follow) cyan else muted) { viewModel.setAutoScroll(!follow) }
                Action(Icons.Default.ContentCopy, "Copy logs", muted) {
                    clipboard.setText(AnnotatedString(logs.joinToString("\n") { it.rawLine }.takeLast(100000)))
                }
                Action(Icons.Default.DeleteOutline, "Clear logs", muted, viewModel::clearLogs)
            }
            Row(Modifier.fillMaxWidth().height(38.dp).panel(6, navy).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Search, null, Modifier.size(16.dp), muted)
                BasicTextField(query, viewModel::setSearchQuery, Modifier.weight(1f), singleLine = true,
                    cursorBrush = SolidColor(cyan), textStyle = TextStyle(Color.White, 12.sp, fontFamily = FontFamily.Monospace)) { field ->
                    Box {
                        if (query.isEmpty()) Mono("Filter tag, package, or regex...", 12, muted, false)
                        field()
                    }
                }
                if (query.isNotEmpty()) Icon(Icons.Default.Close, "Clear filter", Modifier.size(18.dp).clickable { viewModel.setSearchQuery("") }, muted)
            }
            Row(Modifier.fillMaxWidth().height(40.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                LogLevel.entries.forEach { item ->
                    val active = (level ?: LogLevel.VERBOSE) == item
                    val tint = item.tint()
                    Box(Modifier.weight(if (active) 1.45f else 1f).height(30.dp)
                        .panel(4, if (active) tint.copy(.17f) else navy, if (active) tint.copy(.55f) else borderBlue)
                        .clickable { viewModel.setLevelFilter(item) }, contentAlignment = Alignment.Center) {
                        val label = if (item == LogLevel.WARNING) "WARN" else item.displayName.uppercase()
                        Mono((if (active) "✓  " else "") + label, 10, tint)
                    }
                }
            }
            Box(Modifier.fillMaxSize().panel(8, ink.copy(.8f), borderBlue.copy(.55f)).padding(11.dp)) {
                if (logs.isEmpty()) Mono("No logs", 12, muted)
                LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(logs, key = { it.id }) { entry ->
                        Mono(entry.rawLine, 11, entry.level.tint(), false, lines = Int.MAX_VALUE)
                    }
                }
            }
        }
    }
}
