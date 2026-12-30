package com.andikatp.devkit.features.logcat

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class LogcatViewModelTest {

    private lateinit var application: Application
    private lateinit var viewModel: LogcatViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        application = RuntimeEnvironment.getApplication()
        viewModel = LogcatViewModel(application)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialLogsState() = runTest {
        testScheduler.advanceUntilIdle()
        assertNotNull(viewModel.logs.value)
        assertFalse(viewModel.isPaused.value)
        assertTrue(viewModel.autoScroll.value)
    }

    @Test
    fun testAppendMockLogAndFiltering() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.clearLogs()
        assertEquals(0, viewModel.logs.value.size)

        val logInfo = LogItem(
            id = 1L,
            timestamp = "10-12 15:30:45.123",
            pid = "1234",
            tid = "5678",
            level = LogLevel.INFO,
            tag = "TestTag",
            message = "Info log message",
            rawLine = "10-12 15:30:45.123 1234 5678 I TestTag: Info log message"
        )

        val logError = LogItem(
            id = 2L,
            timestamp = "10-12 15:30:46.123",
            pid = "1234",
            tid = "5678",
            level = LogLevel.ERROR,
            tag = "ErrorTag",
            message = "Error log message",
            rawLine = "10-12 15:30:46.123 1234 5678 E ErrorTag: Error log message"
        )

        viewModel.appendMockLogForTest(logInfo)
        viewModel.appendMockLogForTest(logError)
        testScheduler.advanceUntilIdle()

        assertEquals(2, viewModel.logs.value.size)

        // Test level filter
        viewModel.setLevelFilter(LogLevel.ERROR)
        testScheduler.advanceUntilIdle()
        assertEquals(1, viewModel.logs.value.size)
        assertEquals(LogLevel.ERROR, viewModel.logs.value[0].level)

        // Reset level filter
        viewModel.setLevelFilter(null)
        testScheduler.advanceUntilIdle()
        assertEquals(2, viewModel.logs.value.size)

        // Test search query filter
        viewModel.setSearchQuery("Info")
        testScheduler.advanceUntilIdle()
        assertEquals(1, viewModel.logs.value.size)
        assertEquals("TestTag", viewModel.logs.value[0].tag)

        // Clear search
        viewModel.setSearchQuery("")
        testScheduler.advanceUntilIdle()
        assertEquals(2, viewModel.logs.value.size)

        // Clear logs
        viewModel.clearLogs()
        testScheduler.advanceUntilIdle()
        assertEquals(0, viewModel.logs.value.size)
    }

    @Test
    fun testPauseAndResume() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.clearLogs()
        assertFalse(viewModel.isPaused.value)

        viewModel.togglePause()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.isPaused.value)

        val logItem = LogItem(
            id = 10L,
            timestamp = "10-12 15:30:47.123",
            pid = "1234",
            tid = "5678",
            level = LogLevel.DEBUG,
            tag = "DebugTag",
            message = "Debug message while paused",
            rawLine = "10-12 15:30:47.123 1234 5678 D DebugTag: Debug message while paused"
        )
        viewModel.appendMockLogForTest(logItem)
        testScheduler.advanceUntilIdle()

        // While paused, filtered/visible logs should remain empty
        assertEquals(0, viewModel.logs.value.size)

        // Resume
        viewModel.togglePause()
        testScheduler.advanceUntilIdle()
        assertFalse(viewModel.isPaused.value)
        assertEquals(1, viewModel.logs.value.size)
    }
}
