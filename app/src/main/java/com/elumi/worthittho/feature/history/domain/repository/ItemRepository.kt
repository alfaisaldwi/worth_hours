package com.elumi.worthittho.feature.history.domain.repository

import com.elumi.worthittho.feature.history.domain.model.Item
import com.elumi.worthittho.feature.history.domain.model.Status
import kotlinx.coroutines.flow.StateFlow

interface ItemRepository {
    val items: StateFlow<List<Item>>
    fun add(item: Item)
    fun updateStatus(id: String, status: Status)
}
