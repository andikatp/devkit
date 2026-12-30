package com.andikatp.devkit.features.dashboard

import android.app.Application
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DashboardViewModelTest {

    private lateinit var application: Application
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        application = RuntimeEnvironment.getApplication()
        viewModel = DashboardViewModel(application)
    }

    @Test
    fun testInitialDeviceInfo() {
        val deviceState = viewModel.deviceInfo.value
        assertNotNull(deviceState)
        assertNotNull(deviceState.model)
        assertNotNull(deviceState.androidVersion)
    }

    @Test
    fun testInitialNetworkInfo() {
        val networkState = viewModel.networkInfo.value
        assertNotNull(networkState)
        assertNotNull(networkState.connectionType)
    }

    @Test
    fun testToggleWirelessAdbGuide() {
        val initial = viewModel.wirelessAdbGuideExpanded.value
        viewModel.toggleWirelessAdbGuide()
        assertEquals(!initial, viewModel.wirelessAdbGuideExpanded.value)
    }

    @Test
    fun testRunPingUpdatesState() {
        viewModel.runPing("127.0.0.1")
        // Allow background coroutine to update state
        Thread.sleep(600)
        val pingState = viewModel.pingState.value
        assertNotNull(pingState)
        assertEquals("127.0.0.1", pingState.targetHost)
    }
}
