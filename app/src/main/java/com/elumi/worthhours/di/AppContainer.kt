package com.elumi.worthhours.di

import android.content.Context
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

class AppContainer(context: Context) {
    private val prefs = context.getSharedPreferences("worthittho", Context.MODE_PRIVATE)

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
