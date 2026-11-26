package com.elumi.worthittho.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Penyimpanan lokal sederhana (JSON di SharedPreferences). Tanpa akun, tanpa internet. */
class Repository(context: Context) {
    private val sp = context.getSharedPreferences("worthittho", Context.MODE_PRIVATE)

    private val _profiles = MutableStateFlow(load("profiles") { it.toProfile() })
    private val _items = MutableStateFlow(load("items") { it.toItem() })
    val profiles: StateFlow<List<Profile>> = _profiles
    val items: StateFlow<List<Item>> = _items

    fun saveProfile(p: Profile) {
        var list = _profiles.value
        list = if (list.any { it.id == p.id }) list.map { if (it.id == p.id) p else it } else list + p
        if (p.active) list = list.map { it.copy(active = it.id == p.id) }
        if (list.none { it.active }) list = list.mapIndexed { i, x -> x.copy(active = i == 0) }
        _profiles.value = list
        persist("profiles", list.map { it.toJson() })
    }

    fun setActive(id: String) {
        val list = _profiles.value.map { it.copy(active = it.id == id) }
        _profiles.value = list
        persist("profiles", list.map { it.toJson() })
    }

    fun addItem(item: Item) {
        _items.value = listOf(item) + _items.value
        persist("items", _items.value.map { it.toJson() })
    }

    fun updateStatus(id: String, status: Status) {
        _items.value = _items.value.map {
            if (it.id == id) it.copy(status = status, waitUntil = null) else it
        }
        persist("items", _items.value.map { it.toJson() })
    }

    private fun <T> load(key: String, parse: (JSONObject) -> T): List<T> = runCatching {
        val arr = JSONArray(sp.getString(key, "[]"))
        (0 until arr.length()).map { parse(arr.getJSONObject(it)) }
    }.getOrDefault(emptyList())

    private fun persist(key: String, list: List<JSONObject>) {
        sp.edit().putString(key, JSONArray(list).toString()).apply()
    }
}

private fun Profile.toJson() = JSONObject()
    .put("id", id).put("name", name).put("salary", salary)
    .put("days", JSONArray(workDays.toList())).put("hours", hoursPerDay).put("active", active)

private fun JSONObject.toProfile(): Profile {
    val a = getJSONArray("days")
    return Profile(
        getString("id"), getString("name"), getLong("salary"),
        (0 until a.length()).map { a.getInt(it) }.toSet(),
        getDouble("hours"), getBoolean("active"),
    )
}

private fun Item.toJson() = JSONObject()
    .put("id", id).put("profileId", profileId).put("name", name).put("price", price)
    .put("hours", hours).put("status", status.name).put("createdAt", createdAt)
    .put("waitUntil", waitUntil ?: -1L)

private fun JSONObject.toItem() = Item(
    getString("id"), getString("profileId"), getString("name"), getLong("price"),
    getDouble("hours"), Status.valueOf(getString("status")), getLong("createdAt"),
    optLong("waitUntil", -1L).takeIf { it > 0 },
)
