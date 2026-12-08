package com.elumi.worthittho.feature.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elumi.worthittho.core.common.Fmt
import com.elumi.worthittho.feature.history.domain.model.Item
import com.elumi.worthittho.feature.history.domain.model.Status
import com.elumi.worthittho.feature.history.domain.repository.ItemRepository
import com.elumi.worthittho.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val profileName: String = "",
    val items: List<Item> = emptyList(),
    val savedAmount: Long = 0,
    val savedHours: Double = 0.0,
)

class HistoryViewModel(profiles: ProfileRepository, private val repository: ItemRepository) : ViewModel() {
    val state: StateFlow<HistoryUiState> = combine(profiles.activeProfile, repository.items) { profile, all ->
        val mine = all.filter { it.profileId == profile?.id }
        val saved = mine.filter { it.status == Status.SKIPPED && Fmt.isThisMonth(it.createdAt) }
        HistoryUiState(profile?.name.orEmpty(), mine, saved.sumOf { it.price }, saved.sumOf { it.hours })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HistoryUiState())

    fun resolve(id: String, status: Status) = repository.updateStatus(id, status)
}
