package com.elumi.worthittho.di

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.elumi.worthittho.feature.calculator.domain.RecordDecisionUseCase
import com.elumi.worthittho.feature.calculator.presentation.CalculatorViewModel
import com.elumi.worthittho.feature.history.data.ItemRepositoryImpl
import com.elumi.worthittho.feature.history.domain.repository.ItemRepository
import com.elumi.worthittho.feature.history.presentation.HistoryViewModel
import com.elumi.worthittho.feature.pricescan.data.MlKitLineRecognizer
import com.elumi.worthittho.feature.pricescan.domain.ScanPriceUseCase
import com.elumi.worthittho.feature.profile.data.ProfileRepositoryImpl
import com.elumi.worthittho.feature.profile.domain.repository.ProfileRepository
import com.elumi.worthittho.feature.profile.presentation.ProfileViewModel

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
