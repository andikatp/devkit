package com.andikatp.devkit.features.permissions

import android.app.Application
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PermissionsViewModelTest {

    private lateinit var application: Application
    private lateinit var viewModel: PermissionsViewModel

    @Before
    fun setUp() {
        application = RuntimeEnvironment.getApplication()
        viewModel = PermissionsViewModel(application)
    }

    @Test
    fun testInitialPermissionsState() {
        val state = viewModel.uiState.value
        assertNotNull(state)
        assertTrue(state.permissions.isNotEmpty())
        assertTrue(state.totalCount > 0)
        assertNotNull(state.packageName)
        assertTrue(state.adbCommand.contains("adb shell pm grant"))
    }

    @Test
    fun testRefreshPermissions() {
        viewModel.refreshPermissions()
        val state = viewModel.uiState.value
        assertNotNull(state.permissions)
        // Check that Write Secure Settings is present in permissions list
        val secureSettingsPerm = state.permissions.find { it.isPrivileged }
        assertNotNull(secureSettingsPerm)
        assertEquals("Write Secure Settings", secureSettingsPerm?.name)
    }
}
