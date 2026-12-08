package com.elumi.worthittho.feature.profile.domain.model

data class Profile(
    val id: String,
    val name: String,
    val salary: Long,
    val workDays: Set<Int>,
    val hoursPerDay: Double,
    val active: Boolean,
)
