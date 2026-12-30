package com.andikatp.devkit.features.logcat

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

enum class LogLevel(val symbol: String, val displayName: String) {
    VERBOSE("V", "Verbose"),
    DEBUG("D", "Debug"),
    INFO("I", "Info"),
    WARNING("W", "Warning"),
    ERROR("E", "Error")
}

data class LogItem(
    val id: Long,
    val timestamp: String,
    val pid: String,
    val tid: String,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val rawLine: String
)

class LogcatViewModel(application: Application) : AndroidViewModel(application) {

    private val _allLogs = mutableListOf<LogItem>()
    private val _logsState = MutableStateFlow<List<LogItem>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLevel = MutableStateFlow<LogLevel?>(null) // null = All
    val selectedLevel: StateFlow<LogLevel?> = _selectedLevel.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _autoScroll = MutableStateFlow(true)
    val autoScroll: StateFlow<Boolean> = _autoScroll.asStateFlow()

    val logs: StateFlow<List<LogItem>> = combine(
        _logsState,
        _searchQuery,
        _selectedLevel
    ) { logsList, query, levelFilter ->
        logsList.filter { item ->
            val matchesLevel = levelFilter == null || item.level.ordinal >= levelFilter.ordinal
            val matchesQuery = query.isBlank() ||
                item.tag.contains(query, ignoreCase = true) ||
                item.message.contains(query, ignoreCase = true) ||
                item.pid.contains(query, ignoreCase = true) ||
                item.rawLine.contains(query, ignoreCase = true)
            matchesLevel && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var logcatJob: Job? = null
    private var idCounter = 0L

    init {
        startLogcatStream()
    }

    fun startLogcatStream() {
        if (logcatJob?.isActive == true) return
        val isRobolectric = Build.FINGERPRINT?.contains("robolectric", ignoreCase = true) == true
        if (isRobolectric) {
            return
        }

        logcatJob = viewModelScope.launch(Dispatchers.IO) {
            var process: Process? = null
            try {
                process = ProcessBuilder("logcat", "-v", "threadtime").start()
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                while (isActive) {
                    val line = reader.readLine() ?: break
                    val parsed = parseLogLine(idCounter++, line)
                    synchronized(_allLogs) {
                        _allLogs.add(parsed)
                        if (_allLogs.size > 5000) {
                            _allLogs.removeAt(0)
                        }
                    }
                    if (!_isPaused.value) {
                        _logsState.value = synchronized(_allLogs) { _allLogs.toList() }
                    }
                }
            } catch (e: Exception) {
                val fallbackItem = LogItem(
                    id = idCounter++,
                    timestamp = "00-00 00:00:00.000",
                    pid = "1000",
                    tid = "1000",
                    level = LogLevel.ERROR,
                    tag = "DevkitLogcat",
                    message = "Failed to start logcat process: ${e.message}",
                    rawLine = "Failed to start logcat process: ${e.message}"
                )
                synchronized(_allLogs) {
                    _allLogs.add(fallbackItem)
                }
                _logsState.value = _allLogs.toList()
            } finally {
                process?.destroy()
            }
        }
    }

    fun stopLogcatStream() {
        logcatJob?.cancel()
        logcatJob = null
    }

    fun togglePause() {
        _isPaused.update { paused ->
            val newPaused = !paused
            if (!newPaused) {
                _logsState.value = synchronized(_allLogs) { _allLogs.toList() }
            }
            newPaused
        }
    }

    fun clearLogs() {
        synchronized(_allLogs) {
            _allLogs.clear()
        }
        _logsState.value = emptyList()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLevelFilter(level: LogLevel?) {
        _selectedLevel.value = level
    }

    fun setAutoScroll(enabled: Boolean) {
        _autoScroll.value = enabled
    }

    fun appendMockLogForTest(logItem: LogItem) {
        synchronized(_allLogs) {
            _allLogs.add(logItem)
            if (_allLogs.size > 5000) {
                _allLogs.removeAt(0)
            }
        }
        if (!_isPaused.value) {
            _logsState.value = synchronized(_allLogs) { _allLogs.toList() }
        }
    }

    private fun parseLogLine(id: Long, line: String): LogItem {
        val regex = Regex("^(\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2}\\.\\d{3})\\s+(\\d+)\\s+(\\d+)\\s+([VDIWE])\\s+(.*?):\\s?(.*)$")
        val match = regex.find(line)
        if (match != null) {
            val (timestamp, pid, tid, levelChar, tag, message) = match.destructured
            val level = when (levelChar) {
                "V" -> LogLevel.VERBOSE
                "D" -> LogLevel.DEBUG
                "I" -> LogLevel.INFO
                "W" -> LogLevel.WARNING
                "E" -> LogLevel.ERROR
                else -> LogLevel.VERBOSE
            }
            return LogItem(
                id = id,
                timestamp = timestamp,
                pid = pid,
                tid = tid,
                level = level,
                tag = tag.trim(),
                message = message,
                rawLine = line
            )
        } else {
            return LogItem(
                id = id,
                timestamp = "",
                pid = "-",
                tid = "-",
                level = LogLevel.INFO,
                tag = "System",
                message = line,
                rawLine = line
            )
        }
    }

    override fun onCleared() {
        stopLogcatStream()
    }
}
