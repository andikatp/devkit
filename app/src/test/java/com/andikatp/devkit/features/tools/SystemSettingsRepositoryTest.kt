package com.andikatp.devkit.features.tools

import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SystemSettingsRepositoryTest {

    private lateinit var context: Context
    private lateinit var repository: SystemSettingsRepository

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        repository = SystemSettingsRepository(context)
    }

    @Test
    fun testDefaultSettingsAreDefined() {
        assertNotNull(SystemSettingsRepository.DEFAULT_SETTINGS)
        assertTrue(SystemSettingsRepository.DEFAULT_SETTINGS.isNotEmpty())

        val windowAnimScale = SystemSettingsRepository.DEFAULT_SETTINGS.find { it.key == SystemSettingsRepository.KEY_WINDOW_ANIMATION_SCALE }
        assertNotNull(windowAnimScale)
        assertEquals("Window Animation Scale", windowAnimScale?.displayName)
        assertEquals(SettingType.GLOBAL, windowAnimScale?.type)
    }

    @Test
    fun testGetAndSetIntSetting() {
        val key = "test_int_setting"
        val defaultValue = 42

        val initial = repository.getInt(SettingType.GLOBAL, key, defaultValue)
        assertEquals(defaultValue, initial)

        val success = repository.setInt(SettingType.GLOBAL, key, 100)
        assertTrue(success)

        val updated = repository.getInt(SettingType.GLOBAL, key, defaultValue)
        assertEquals(100, updated)
    }

    @Test
    fun testGetAndSetFloatSetting() {
        val key = "test_float_setting"
        val defaultValue = 1.0f

        val initial = repository.getFloat(SettingType.GLOBAL, key, defaultValue)
        assertEquals(defaultValue, initial, 0.001f)

        val success = repository.setFloat(SettingType.GLOBAL, key, 1.5f)
        assertTrue(success)

        val updated = repository.getFloat(SettingType.GLOBAL, key, defaultValue)
        assertEquals(1.5f, updated, 0.001f)
    }

    @Test
    fun testGetAndSetStringSetting() {
        val key = "test_string_setting"
        val defaultValue = "default"

        val initial = repository.getString(SettingType.GLOBAL, key, defaultValue)
        assertEquals(defaultValue, initial)

        val success = repository.setString(SettingType.GLOBAL, key, "custom_value")
        assertTrue(success)

        val updated = repository.getString(SettingType.GLOBAL, key, defaultValue)
        assertEquals("custom_value", updated)
    }
}
