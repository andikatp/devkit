package com.andikatp.devkit.features.tools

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
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowLooper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ToolsViewModelTest {

    private lateinit var application: Application
    private lateinit var viewModel: ToolsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        application = RuntimeEnvironment.getApplication()
        Shadows.shadowOf(application).grantPermissions(
            android.Manifest.permission.WRITE_SECURE_SETTINGS,
            android.Manifest.permission.WRITE_SETTINGS
        )
        viewModel = ToolsViewModel(application)
        viewModel.clearCache()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialScales() = runTest {
        testScheduler.advanceUntilIdle()
        assertNotNull(viewModel.windowAnimationScale)
        assertNotNull(viewModel.transitionAnimationScale)
        assertNotNull(viewModel.animatorDurationScale)
    }

    @Test
    fun testUpdateAnimationScales() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.setWindowAnimationScale(1.5f)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertEquals(1.5f, viewModel.windowAnimationScale.value, 0.001f)

        viewModel.setTransitionAnimationScale(0.5f)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertEquals(0.5f, viewModel.transitionAnimationScale.value, 0.001f)

        viewModel.setAnimatorDurationScale(2.0f)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertEquals(2.0f, viewModel.animatorDurationScale.value, 0.001f)
    }

    @Test
    fun testPointerLocationToggle() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.setPointerLocation(true)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.pointerLocation.value)

        viewModel.setPointerLocation(false)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertFalse(viewModel.pointerLocation.value)
    }

    @Test
    fun testStayAwakeToggle() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.setStayAwake(true)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.stayAwake.value)

        viewModel.setStayAwake(false)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertFalse(viewModel.stayAwake.value)
    }

    @Test
    fun testDebugOverlaysToggles() = runTest {
        testScheduler.advanceUntilIdle()
        viewModel.setLayoutBounds(true)
        Shadows.shadowOf(application).grantPermissions(
            android.Manifest.permission.WRITE_SECURE_SETTINGS,
            android.Manifest.permission.WRITE_SETTINGS
        )
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.layoutBounds.value)

        viewModel.setGpuOverdraw(true)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.gpuOverdraw.value)

        viewModel.setForceRtl(true)
        ShadowLooper.idleMainLooper()
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.forceRtl.value)
    }
}
