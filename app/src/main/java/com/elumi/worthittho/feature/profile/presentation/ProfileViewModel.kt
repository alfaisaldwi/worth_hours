package com.elumi.worthittho.feature.profile.presentation

import androidx.lifecycle.ViewModel
import com.elumi.worthittho.feature.profile.domain.model.Profile
import com.elumi.worthittho.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    val profiles: StateFlow<List<Profile>> = repository.profiles
    fun find(id: String?): Profile? = id?.let { i -> repository.profiles.value.firstOrNull { it.id == i } }
    fun save(profile: Profile) = repository.save(profile)
    fun setActive(id: String) = repository.setActive(id)
    fun newId(): String = UUID.randomUUID().toString()
}
