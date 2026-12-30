package com.andikatp.devkit.features.dashboard

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections

data class DeviceInfoState(
    val model: String = Build.MODEL,
    val manufacturer: String = Build.MANUFACTURER,
    val androidVersion: String = Build.VERSION.RELEASE,
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val batteryLevel: Int = 100,
    val isCharging: Boolean = false,
    val uptimeFormatted: String = ""
)

data class NetworkInfoState(
    val connectionType: String = "Unknown",
    val ipAddress: String = "Unavailable",
    val ssid: String = "N/A",
    val isConnected: Boolean = false
)

data class PingState(
    val targetHost: String = "8.8.8.8",
    val status: String = "Idle",
    val latencyMs: Long = -1L,
    val isRunning: Boolean = false,
    val history: List<String> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext

    private val _deviceInfo = MutableStateFlow(DeviceInfoState())
    val deviceInfo: StateFlow<DeviceInfoState> = _deviceInfo.asStateFlow()

    private val _networkInfo = MutableStateFlow(NetworkInfoState())
    val networkInfo: StateFlow<NetworkInfoState> = _networkInfo.asStateFlow()

    private val _pingState = MutableStateFlow(PingState())
    val pingState: StateFlow<PingState> = _pingState.asStateFlow()

    private val _wirelessAdbGuideExpanded = MutableStateFlow(true)
    val wirelessAdbGuideExpanded: StateFlow<Boolean> = _wirelessAdbGuideExpanded.asStateFlow()

    init {
        refreshDeviceInfo()
        refreshNetworkInfo()
    }

    fun refreshDeviceInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            val batteryStatus: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = if (level >= 0 && scale > 0) {
                (level * 100 / scale.toFloat()).toInt()
            } else {
                100
            }

            val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

            val elapsedMillis = SystemClock.elapsedRealtime()
            val uptimeFormatted = formatUptime(elapsedMillis)

            _deviceInfo.update {
                it.copy(
                    model = Build.MODEL,
                    manufacturer = Build.MANUFACTURER,
                    androidVersion = Build.VERSION.RELEASE,
                    sdkInt = Build.VERSION.SDK_INT,
                    batteryLevel = batteryPct,
                    isCharging = isCharging,
                    uptimeFormatted = uptimeFormatted
                )
            }
        }
    }

    fun refreshNetworkInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            val connManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = connManager?.activeNetwork
            val capabilities = connManager?.getNetworkCapabilities(network)

            val isConnected = capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            )

            val connType = when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Cellular"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                else -> "Disconnected"
            }

            val ip = getLocalIpAddress() ?: "127.0.0.1"
            val ssid = if (connType == "Wi-Fi") getWifiSsid() else "N/A"

            _networkInfo.update {
                it.copy(
                    connectionType = connType,
                    ipAddress = ip,
                    ssid = ssid,
                    isConnected = isConnected
                )
            }
        }
    }

    fun runPing(host: String) {
        if (host.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            _pingState.update { it.copy(targetHost = host, isRunning = true, status = "Pinging $host...") }
            val startTime = System.currentTimeMillis()
            var success: Boolean
            var latency = -1L

            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(host, 53), 3000)
                latency = System.currentTimeMillis() - startTime
                socket.close()
                success = true
            } catch (e: Exception) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(host, 80), 3000)
                    latency = System.currentTimeMillis() - startTime
                    socket.close()
                    success = true
                } catch (e2: Exception) {
                    success = false
                }
            }

            val resultMsg = if (success) "Success: ${latency}ms latency" else "Failed / Timeout"
            val historyEntry = "$host -> $resultMsg"

            _pingState.update { current ->
                current.copy(
                    status = resultMsg,
                    latencyMs = if (success) latency else -1L,
                    isRunning = false,
                    history = listOf(historyEntry) + current.history.take(4)
                )
            }
        }
    }

    fun toggleWirelessAdbGuide() {
        _wirelessAdbGuideExpanded.update { !it }
    }

    private fun getLocalIpAddress(): String? {
        try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces.sortedByDescending { it.name.startsWith("wlan") }) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress) {
                        val sAddr = addr.hostAddress ?: continue
                        val isIPv4 = sAddr.indexOf(':') < 0
                        if (isIPv4) return sAddr
                    }
                }
            }
        } catch (e: Exception) {
            // ignore
        }
        return null
    }

    @Suppress("DEPRECATION")
    private fun getWifiSsid(): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val info = wifiManager?.connectionInfo
            val ssid = info?.ssid
            if (ssid != null && ssid != "<unknown ssid>") {
                ssid.removeSurrounding("\"")
            } else {
                "Connected Wi-Fi"
            }
        } catch (e: Exception) {
            "Connected Wi-Fi"
        }
    }

    private fun formatUptime(millis: Long): String {
        val seconds = millis / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return "${hours}h ${minutes}m"
    }
}
