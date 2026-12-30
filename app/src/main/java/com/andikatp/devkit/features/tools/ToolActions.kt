package com.andikatp.devkit.features.tools

import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.text.format.Formatter
import java.util.Locale

internal fun openDeepLink(context: Context, text: String): String {
    val value = text.trim()
    val uri = Uri.parse(value)
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    if (scheme == null || !scheme.matches(Regex("[a-z][a-z0-9+.-]*")) ||
        value.any { it.isWhitespace() || it.isISOControl() } || uri.schemeSpecificPart.isNullOrBlank()
    ) return "Enter a URI with a scheme. Encode spaces as %20."
    if (scheme in setOf("file", "content", "intent", "javascript", "data", "android-app", "android.resource"))
        return "Use a web link or a custom app scheme."
    if (scheme in setOf("http", "https") && uri.host.isNullOrBlank()) return "A web link needs a host."
    // Dispatch only the entered URI. Never parse embedded intent extras or grant URI access.
    val intent = Intent(Intent.ACTION_VIEW, uri.normalizeScheme()).addCategory(Intent.CATEGORY_BROWSABLE)
    return try {
        context.startActivity(intent)
        "Sent to Android. Check the destination in the app that opened."
    } catch (_: ActivityNotFoundException) {
        "No app handles this link."
    } catch (_: SecurityException) {
        "Android blocked this link."
    }
}

internal fun deviceReport(context: Context): String = buildString {
    val metrics = context.resources.displayMetrics
    val ram = ActivityManager.MemoryInfo()
    context.getSystemService(ActivityManager::class.java).getMemoryInfo(ram)
    val storage = StatFs(context.filesDir.path)
    fun size(bytes: Long) = Formatter.formatFileSize(context, bytes)
    appendLine("${Build.MANUFACTURER} ${Build.MODEL}")
    appendLine("Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}")
    appendLine("Patch  ${Build.VERSION.SECURITY_PATCH}")
    appendLine("Build  ${Build.DISPLAY}")
    appendLine("ABI    ${Build.SUPPORTED_ABIS.joinToString()}")
    appendLine("Display  ${metrics.widthPixels} × ${metrics.heightPixels} px")
    appendLine("Density  ${metrics.densityDpi} dpi • ${metrics.density}×")
    appendLine("RAM free  ${size(ram.availMem)} / ${size(ram.totalMem)}")
    append("Disk free  ${size(storage.availableBytes)} / ${size(storage.totalBytes)}")
}

internal fun networkReport(context: Context): String {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    val network = manager.activeNetwork ?: return "No active network."
    val caps = manager.getNetworkCapabilities(network) ?: return "Network unavailable."
    val properties = manager.getLinkProperties(network) ?: return "Network details unavailable."
    return buildString {
        appendLine(when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Other network"
        })
        appendLine("Interface  ${properties.interfaceName ?: "Unknown"}")
        appendLine("Internet validated  ${caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)}")
        appendLine("Metered  ${manager.isActiveNetworkMetered}")
        properties.linkAddresses.forEach { appendLine("IP   ${it.address.hostAddress}") }
        properties.dnsServers.forEach { appendLine("DNS  ${it.hostAddress}") }
    }.trimEnd()
}
