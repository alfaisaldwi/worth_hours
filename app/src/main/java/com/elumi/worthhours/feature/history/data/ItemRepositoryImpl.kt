package com.elumi.worthhours.feature.history.data

import android.content.SharedPreferences
import com.elumi.worthhours.feature.history.domain.model.Item
import com.elumi.worthhours.feature.history.domain.model.Status
import com.elumi.worthhours.feature.history.domain.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

class ItemRepositoryImpl(private val prefs: SharedPreferences) : ItemRepository {
    private val _items = MutableStateFlow(read())
    override val items: StateFlow<List<Item>> = _items

    override fun add(item: Item) = publish(listOf(item) + _items.value)

    override fun updateStatus(id: String, status: Status) =
        publish(_items.value.map { if (it.id == id) it.copy(status = status, waitUntil = null) else it })

    private fun publish(list: List<Item>) {
        _items.value = list
        prefs.edit().putString(KEY, JSONArray(list.map { it.toJson() }).toString()).apply()
    }

    private fun read(): List<Item> = runCatching {
        val arr = JSONArray(prefs.getString(KEY, "[]"))
        (0 until arr.length()).map { arr.getJSONObject(it).toItem() }
    }.getOrDefault(emptyList())

    private companion object { const val KEY = "items" }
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
