package com.andikatp.devkit.features.tools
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun ToolsScreen(modifier: Modifier, onPermissions: () -> Unit = {}, viewModel: ToolsViewModel = viewModel()) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val resolver = context.contentResolver
    val direct = context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == 0
    var tip by rememberSaveable { mutableStateOf(true) }
    var taps by remember { mutableStateOf(false) }
    var demo by remember { mutableStateOf(false) }
    val dark = isSystemInDarkTheme()
    val pointer by viewModel.pointerLocation.collectAsStateWithLifecycle()
    val awake by viewModel.stayAwake.collectAsStateWithLifecycle()
    val bounds by viewModel.layoutBounds.collectAsStateWithLifecycle()
    val gpu by viewModel.gpuOverdraw.collectAsStateWithLifecycle()
    val rtl by viewModel.forceRtl.collectAsStateWithLifecycle()
    val window by viewModel.windowAnimationScale.collectAsStateWithLifecycle()
    val transition by viewModel.transitionAnimationScale.collectAsStateWithLifecycle()
    val animator by viewModel.animatorDurationScale.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        taps = Settings.System.getInt(resolver, "show_touches", 0) == 1
        demo = Settings.Global.getInt(resolver, "sysui_demo_on", 0) == 1
        onPauseOrDispose {}
    }
    fun open(action: String = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) {
        try { context.startActivity(Intent(action)) }
        catch (_: android.content.ActivityNotFoundException) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }
    fun privileged(change: () -> Unit) {
        if (direct) change() else open()
    }
    ConsoleGrid {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp, 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TabHeader(onPermissions)
            Row(Modifier.height(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Construction, null, Modifier.size(20.dp), cyan)
                Spacer(Modifier.width(10.dp))
                Mono("DEVELOPER TOOLS", 17, spacing = .6f)
            }
            if (tip && !direct) {
                val command = "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
                Column(Modifier.fillMaxWidth().panel(8, amber.copy(.08f), amber.copy(.45f)).padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WarningAmber, null, Modifier.size(18.dp), amber)
                        Spacer(Modifier.width(8.dp))
                        Mono("DIRECT ADB MODE RECOMMENDED", 12, amber)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.Close, "Dismiss", Modifier.size(18.dp).clickable { tip = false }, muted)
                    }
                    Mono("To enable 1-tap direct toggles without opening system settings, grant WRITE_SECURE_SETTINGS via ADB:", 11, muted, false, .5f, 5)
                    Box(Modifier.fillMaxWidth().panel(5, Color.Black.copy(.5f)).padding(9.dp)) {
                        Mono(command, 10, cyan, false, lines = 4)
                    }
                    Row(Modifier.fillMaxWidth().panel(8, navy).heightIn(min = 128.5.dp).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Security, null, Modifier.size(18.dp), cyan)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Mono("Android Security Delay & Permission Tip", 11)
                            Mono("Some devices restrict ADB permission changes. Check your device administrator’s policy if Android refuses the grant. You can still open system settings manually without direct access. Direct access is optional.", 10, muted, false, .45f, 10)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f).height(40.dp).panel(6, Color.Transparent, amber)
                            .clickable { clipboard.setText(AnnotatedString(command)) }, contentAlignment = Alignment.Center) { Mono("⧉  COPY COMMAND", 10, amber) }
                        Box(Modifier.weight(1f).height(40.dp).panel(6, Color.Transparent, cyan)
                            .clickable { open() }, contentAlignment = Alignment.Center) { Mono("⚙  DEV OPTIONS", 10, cyan) }
                    }
                }
            }
            Mono("1-TAP UNROOTED DEVELOPER UTILITIES", 11, muted, spacing = 1f)
            Tool("Show Taps & Touches", "Display visual circles for touch events", Icons.Default.TouchApp, taps) {
                if (Settings.System.canWrite(context)) {
                    if (Settings.System.putInt(resolver, "show_touches", if (taps) 0 else 1)) taps = !taps
                } else open()
            }
            Tool("Pointer Location Overlay", "Screen header showing exact touch coordinates", Icons.Default.GpsFixed, pointer) {
                if (Settings.System.canWrite(context)) viewModel.setPointerLocation(!pointer) else open()
            }
            Tool("Stay Awake While Plugged In", "Keep screen awake when connected to USB or charger", Icons.Default.Power, awake) {
                privileged { viewModel.setStayAwake(!awake) }
            }
            Tool("System Demo Mode", "Clean status bar (9:40, 100% battery) for app store screenshots", Icons.Default.ScreenshotMonitor, demo) { open() }
            Tool("Force System Dark Theme", "Instantly toggle system night mode to test app themes", Icons.Default.DarkMode, dark) { open(Settings.ACTION_DISPLAY_SETTINGS) }
            Scale("Animation Scale Override", window, listOf(0f, .5f, 1f, 2f, 5f)) { scale ->
                privileged {
                    viewModel.setWindowAnimationScale(scale)
                    viewModel.setTransitionAnimationScale(scale)
                    viewModel.setAnimatorDurationScale(scale)
                }
            }
            Scale("Font Scale Multiplier", androidx.compose.ui.platform.LocalDensity.current.fontScale, listOf(.85f, 1f, 1.15f, 1.3f)) {
                if (Settings.System.canWrite(context)) Settings.System.putFloat(resolver, Settings.System.FONT_SCALE, it)
                else open(Settings.ACTION_DISPLAY_SETTINGS)
            }
            Mono("ADDITIONAL CONTROLS", 11, muted)
            Tool("Layout Bounds", "Show view boundaries", Icons.Default.GridView, bounds) { privileged { viewModel.setLayoutBounds(!bounds) } }
            Tool("GPU Overdraw", "Highlight overdraw", Icons.Default.Layers, gpu) { privileged { viewModel.setGpuOverdraw(!gpu) } }
            Tool("Force RTL", "Reverse layout direction", Icons.Default.FormatTextdirectionRToL, rtl) { privileged { viewModel.setForceRtl(!rtl) } }
            val options = listOf(0f, .5f, 1f, 1.5f, 2f)
            Scale("Window Animation Scale", window, options) { privileged { viewModel.setWindowAnimationScale(it) } }
            Scale("Transition Animation Scale", transition, options) { privileged { viewModel.setTransitionAnimationScale(it) } }
            Scale("Animator Duration Scale", animator, options) { privileged { viewModel.setAnimatorDurationScale(it) } }
        }
    }
}

@Composable
private fun Tool(title: String, description: String, icon: ImageVector, enabled: Boolean, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().panel(8).clickable(onClick = action).padding(13.dp).heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(22.dp), cyan)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Mono(title, 12, spacing = .45f, lines = 3)
            Mono(description, 10, if (enabled) cyan else muted, enabled, .45f, 4)
        }
        Box(Modifier.padding(end = 4.dp).size(52.dp, 32.dp).panel(16,
            if (enabled) Color(0xff0066ff) else navy, if (enabled) Color(0xff0066ff) else Color.White)
            .padding(horizontal = if (enabled) 4.dp else 8.dp),
            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(if (enabled) 24.dp else 16.dp)
                .background(if (enabled) Color.Black else Color(0xff475569), RoundedCornerShape(50)))
        }
    }
}

@Composable
private fun Scale(title: String, current: Float, values: List<Float>, update: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().panel(8).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Mono(title, 12)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            values.forEach { value ->
                Box(Modifier.weight(1f).height(40.dp).panel(5, if (current == value) cyan else navy)
                    .clickable { update(value) }, contentAlignment = Alignment.Center) {
                    Mono(if (value == 0f) "Off" else "${value}x", 11, if (current == value) ink else cyan)
                }
            }
        }
    }
}
