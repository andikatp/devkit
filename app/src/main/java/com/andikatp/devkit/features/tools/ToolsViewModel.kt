package com.andikatp.devkit.features.tools

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ToolsViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SystemSettingsRepository(application)

    fun clearCache() {
        settingsRepository.clearCache()
    }

    // Animation Scales (Float: 0f, 0.5f, 1f, 1.5f, 2f)
    val windowAnimationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_WINDOW_ANIMATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)

    val transitionAnimationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_TRANSITION_ANIMATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)

    val animatorDurationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_ANIMATOR_DURATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)

    // Pointer Location overlay toggle (Secure Int: 0 or 1 -> Boolean)
    val pointerLocation: StateFlow<Boolean> = settingsRepository.observeInt(
        SettingType.SYSTEM,
        SystemSettingsRepository.KEY_POINTER_LOCATION,
        0
    ).map { it == 1 }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Stay Awake While Plugged In toggle (Global Int: 0 vs >0 -> Boolean)
    val stayAwake: StateFlow<Boolean> = settingsRepository.observeInt(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_STAY_ON_WHILE_PLUGGED_IN,
        0
    ).map { it > 0 }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Layout Bounds toggle (Global String/Boolean -> Boolean)
    val layoutBounds: StateFlow<Boolean> = settingsRepository.observeSetting(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_SHOW_LAYOUT_BOUNDS
    ).map { it == "true" || it == "1" }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Show GPU Overdraw toggle (Global String/Boolean -> Boolean)
    val gpuOverdraw: StateFlow<Boolean> = settingsRepository.observeSetting(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_SHOW_GPU_OVERDRAW
    ).map { it == "true" || it == "show" || it == "count" }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Force RTL Layout Direction toggle (Global String/Boolean -> Boolean)
    val forceRtl: StateFlow<Boolean> = settingsRepository.observeSetting(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_FORCE_RTL
    ).map { it == "true" || it == "1" }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Setters
    fun setWindowAnimationScale(scale: Float) {
        settingsRepository.setFloat(SettingType.GLOBAL, SystemSettingsRepository.KEY_WINDOW_ANIMATION_SCALE, scale)
    }

    fun setTransitionAnimationScale(scale: Float) {
        settingsRepository.setFloat(SettingType.GLOBAL, SystemSettingsRepository.KEY_TRANSITION_ANIMATION_SCALE, scale)
    }

    fun setAnimatorDurationScale(scale: Float) {
        settingsRepository.setFloat(SettingType.GLOBAL, SystemSettingsRepository.KEY_ANIMATOR_DURATION_SCALE, scale)
    }

    fun setPointerLocation(enabled: Boolean) {
        settingsRepository.setInt(SettingType.SYSTEM, SystemSettingsRepository.KEY_POINTER_LOCATION, if (enabled) 1 else 0)
    }

    fun setStayAwake(enabled: Boolean) {
        // 3 = BatteryManager.BATTERY_PLUGGED_AC | BatteryManager.BATTERY_PLUGGED_USB
        settingsRepository.setInt(SettingType.GLOBAL, SystemSettingsRepository.KEY_STAY_ON_WHILE_PLUGGED_IN, if (enabled) 3 else 0)
    }

    fun setLayoutBounds(enabled: Boolean) {
        settingsRepository.setString(SettingType.GLOBAL, SystemSettingsRepository.KEY_SHOW_LAYOUT_BOUNDS, if (enabled) "true" else "false")
    }

    fun setGpuOverdraw(enabled: Boolean) {
        settingsRepository.setString(SettingType.GLOBAL, SystemSettingsRepository.KEY_SHOW_GPU_OVERDRAW, if (enabled) "show" else "false")
    }

    fun setForceRtl(enabled: Boolean) {
        settingsRepository.setString(SettingType.GLOBAL, SystemSettingsRepository.KEY_FORCE_RTL, if (enabled) "true" else "false")
    }
}
