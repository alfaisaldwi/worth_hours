package com.elumi.worthhours.navigation

object Route {
    const val SETUP = "setup"
    const val MAIN = "main"
    const val SCAN = "scan"
    const val EDIT_PROFILE = "profile_edit?profileId={profileId}"
    const val ARG_PROFILE_ID = "profileId"

    fun editProfile(id: String?) = if (id == null) "profile_edit" else "profile_edit?profileId=$id"
}
