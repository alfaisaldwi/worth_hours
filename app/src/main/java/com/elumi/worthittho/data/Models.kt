package com.elumi.worthittho.data

enum class Status { BOUGHT, SKIPPED, WAITING }

data class Profile(
    val id: String,
    val name: String,
    val salary: Long,          // gaji bersih per bulan (rupiah)
    val workDays: Set<Int>,    // 1 = Senin ... 7 = Minggu
    val hoursPerDay: Double,   // default 8.0
    val active: Boolean,
)

data class Item(
    val id: String,
    val profileId: String,
    val name: String,
    val price: Long,
    val hours: Double,         // dihitung saat dicatat, jadi riwayat lama tidak berubah saat gaji diedit
    val status: Status,
    val createdAt: Long,
    val waitUntil: Long?,
)
