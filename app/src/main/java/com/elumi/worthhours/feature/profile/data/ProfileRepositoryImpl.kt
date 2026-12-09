package com.elumi.worthhours.feature.profile.data

import android.content.SharedPreferences
import com.elumi.worthhours.feature.profile.domain.model.Profile
import com.elumi.worthhours.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

class ProfileRepositoryImpl(private val prefs: SharedPreferences) : ProfileRepository {
    private val _profiles = MutableStateFlow(read())
    private val _active = MutableStateFlow(_profiles.value.pickActive())
    override val profiles: StateFlow<List<Profile>> = _profiles
    override val activeProfile: StateFlow<Profile?> = _active

    override fun save(profile: Profile) {
        var list = _profiles.value
        list = if (list.any { it.id == profile.id }) list.map { if (it.id == profile.id) profile else it } else list + profile
        if (profile.active) list = list.map { it.copy(active = it.id == profile.id) }
        publish(list)
    }

    override fun setActive(id: String) = publish(_profiles.value.map { it.copy(active = it.id == id) })

    private fun publish(list: List<Profile>) {
        val fixed = if (list.none { it.active }) list.mapIndexed { i, p -> p.copy(active = i == 0) } else list
        _profiles.value = fixed
        _active.value = fixed.pickActive()
        prefs.edit().putString(KEY, JSONArray(fixed.map { it.toJson() }).toString()).apply()
    }

    private fun read(): List<Profile> = runCatching {
        val arr = JSONArray(prefs.getString(KEY, "[]"))
        (0 until arr.length()).map { arr.getJSONObject(it).toProfile() }
    }.getOrDefault(emptyList())

    private fun List<Profile>.pickActive() = firstOrNull { it.active } ?: firstOrNull()

    private companion object { const val KEY = "profiles" }
}

private fun Profile.toJson() = JSONObject()
    .put("id", id).put("name", name).put("salary", salary)
    .put("days", JSONArray(workDays.toList())).put("hours", hoursPerDay).put("active", active)

private fun JSONObject.toProfile(): Profile {
    val a = getJSONArray("days")
    return Profile(
        getString("id"), getString("name"), getLong("salary"),
        (0 until a.length()).map { a.getInt(it) }.toSet(), getDouble("hours"), getBoolean("active"),
    )
}
