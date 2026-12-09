package com.elumi.worthhours.feature.profile.domain.repository

import com.elumi.worthhours.feature.profile.domain.model.Profile
import kotlinx.coroutines.flow.StateFlow

interface ProfileRepository {
    val profiles: StateFlow<List<Profile>>
    val activeProfile: StateFlow<Profile?>
    fun save(profile: Profile)
    fun setActive(id: String)
}
