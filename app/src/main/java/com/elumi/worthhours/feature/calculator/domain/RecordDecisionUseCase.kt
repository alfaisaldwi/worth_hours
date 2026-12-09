package com.elumi.worthhours.feature.calculator.domain

import com.elumi.worthhours.feature.history.domain.model.Item
import com.elumi.worthhours.feature.history.domain.model.Status
import com.elumi.worthhours.feature.history.domain.repository.ItemRepository
import com.elumi.worthhours.feature.profile.domain.model.Profile
import java.util.UUID

class RecordDecisionUseCase(
    private val items: ItemRepository,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    operator fun invoke(profile: Profile, name: String, price: Long, status: Status) {
        require(price > 0) { "price must be positive" }
        val t = now()
        items.add(
            Item(
                id = newId(), profileId = profile.id, name = name.trim().ifBlank { "Tanpa nama" },
                price = price, hours = WorkCostCalculator.hoursFor(price, profile), status = status, createdAt = t,
                waitUntil = if (status == Status.WAITING) t + WAIT_MILLIS else null,
            ),
        )
    }

    companion object { const val WAIT_MILLIS = 24L * 3600 * 1000 }
}
