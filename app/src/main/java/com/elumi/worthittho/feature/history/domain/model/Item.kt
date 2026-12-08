package com.elumi.worthittho.feature.history.domain.model

enum class Status { BOUGHT, SKIPPED, WAITING }

data class Item(
    val id: String,
    val profileId: String,
    val name: String,
    val price: Long,
    val hours: Double,
    val status: Status,
    val createdAt: Long,
    val waitUntil: Long?,
)
