package com.andikatp.devkit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.andikatp.devkit.features.tools.SettingItem
import com.andikatp.devkit.features.tools.SettingType
import com.andikatp.devkit.features.tools.SystemSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SystemSettingsRepository(application)

    val settingsItems: List<SettingItem> = SystemSettingsRepository.DEFAULT_SETTINGS

    val windowAnimationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_WINDOW_ANIMATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val transitionAnimationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_TRANSITION_ANIMATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val animatorDurationScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_ANIMATOR_DURATION_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val stayAwake: StateFlow<Int> = settingsRepository.observeInt(
        SettingType.GLOBAL,
        SystemSettingsRepository.KEY_STAY_ON_WHILE_PLUGGED_IN,
        0
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pointerLocation: StateFlow<Int> = settingsRepository.observeInt(
        SettingType.SECURE,
        SystemSettingsRepository.KEY_POINTER_LOCATION,
        0
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val screenOffTimeout: StateFlow<Int> = settingsRepository.observeInt(
        SettingType.SYSTEM,
        SystemSettingsRepository.KEY_SCREEN_OFF_TIMEOUT,
        30000
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 30000)

    val fontScale: StateFlow<Float> = settingsRepository.observeFloat(
        SettingType.SYSTEM,
        SystemSettingsRepository.KEY_FONT_SCALE,
        1.0f
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val autoRotate: StateFlow<Int> = settingsRepository.observeInt(
        SettingType.SYSTEM,
        SystemSettingsRepository.KEY_ACCELEROMETER_ROTATION,
        1
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    fun updateFloatSetting(type: SettingType, key: String, value: Float) {
        settingsRepository.setFloat(type, key, value)
    }

    fun updateIntSetting(type: SettingType, key: String, value: Int) {
        settingsRepository.setInt(type, key, value)
    }

    fun updateStringSetting(type: SettingType, key: String, value: String) {
        settingsRepository.setString(type, key, value)
    }
}
