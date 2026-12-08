package com.elumi.worthittho.feature.calculator.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elumi.worthittho.feature.calculator.domain.RecordDecisionUseCase
import com.elumi.worthittho.feature.history.domain.model.Status
import com.elumi.worthittho.feature.pricescan.domain.ScanPriceUseCase
import com.elumi.worthittho.feature.pricescan.presentation.ScanUi
import com.elumi.worthittho.feature.profile.domain.model.Profile
import com.elumi.worthittho.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class CalculatorUiState(
    val price: Long = 0,
    val itemName: String = "",
    val scan: ScanUi? = null,
    val profile: Profile? = null,
    val profiles: List<Profile> = emptyList(),
)

class CalculatorViewModel(
    private val profiles: ProfileRepository,
    private val recordDecision: RecordDecisionUseCase,
    private val scanPrice: ScanPriceUseCase,
) : ViewModel() {
    private data class Local(val price: Long = 0, val name: String = "", val scan: ScanUi? = null)

    private val local = MutableStateFlow(Local())

    val state: StateFlow<CalculatorUiState> =
        combine(local, profiles.profiles, profiles.activeProfile) { l, all, active ->
            CalculatorUiState(l.price, l.name, l.scan, active, all)
        }.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            CalculatorUiState(profile = profiles.activeProfile.value, profiles = profiles.profiles.value),
        )

    fun onPrice(v: Long) = local.update { it.copy(price = v) }
    fun onName(v: String) = local.update { it.copy(name = v) }
    fun selectProfile(id: String) = profiles.setActive(id)

    fun record(status: Status) {
        val profile = profiles.activeProfile.value ?: return
        val s = local.value
        if (s.price <= 0) return
        recordDecision(profile, s.name, s.price, status)
        local.value = Local()
    }

    fun onPhoto(uri: Uri) {
        local.update { it.copy(scan = ScanUi.Loading) }
        scanPrice(uri) { r -> local.update { it.copy(scan = ScanUi.Done(r.main, r.others)) } }
    }

    fun pickPrice(amount: Long) = local.update { it.copy(price = amount, scan = null) }
    fun dismissScan() = local.update { it.copy(scan = null) }
    fun rejectMain() = local.update {
        val d = it.scan as? ScanUi.Done ?: return@update it
        it.copy(scan = if (d.others.isEmpty()) null else d.copy(main = null))
    }
}
