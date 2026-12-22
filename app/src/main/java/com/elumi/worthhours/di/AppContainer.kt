package com.elumi.worthhours.di

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.elumi.worthhours.feature.calculator.domain.RecordDecisionUseCase
import com.elumi.worthhours.feature.calculator.presentation.CalculatorViewModel
import com.elumi.worthhours.feature.history.data.ItemRepositoryImpl
import com.elumi.worthhours.feature.history.domain.repository.ItemRepository
import com.elumi.worthhours.feature.history.presentation.HistoryViewModel
import com.elumi.worthhours.feature.pricescan.data.MlKitLineRecognizer
import com.elumi.worthhours.feature.pricescan.domain.ScanPriceUseCase
import com.elumi.worthhours.feature.profile.data.ProfileRepositoryImpl
import com.elumi.worthhours.feature.profile.domain.repository.ProfileRepository
import com.elumi.worthhours.feature.profile.presentation.ProfileViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppContainer(context: Context) {
    private val prefs = context.getSharedPreferences("worthittho", Context.MODE_PRIVATE)
    private val uiModeManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(UiModeManager::class.java)
    } else null

    private val _darkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val darkMode: StateFlow<Boolean> = _darkMode

    init {
        syncSystemNightMode(_darkMode.value)
    }

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        syncSystemNightMode(enabled)
    }

    private fun syncSystemNightMode(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            uiModeManager?.setApplicationNightMode(
                if (enabled) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO,
            )
        }
    }

    val profileRepository: ProfileRepository = ProfileRepositoryImpl(prefs)
    val itemRepository: ItemRepository = ItemRepositoryImpl(prefs)

    private val recordDecision = RecordDecisionUseCase(itemRepository)
    private val scanPrice = ScanPriceUseCase(MlKitLineRecognizer(context.applicationContext))

    val viewModelFactory = viewModelFactory {
        initializer { ProfileViewModel(profileRepository) }
        initializer { CalculatorViewModel(profileRepository, recordDecision, scanPrice) }
        initializer { HistoryViewModel(profileRepository, itemRepository) }
    }
}
