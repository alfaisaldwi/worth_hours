package com.elumi.worthhours.core.common

fun displayProfileName(name: String, localizedDefault: String): String =
    if (name == "Kerja Utama" || name == "Main Job") localizedDefault else name

fun displayItemName(name: String, localizedUnnamed: String): String =
    if (name.isBlank() || name == "Tanpa nama" || name == "Unnamed item") localizedUnnamed else name
