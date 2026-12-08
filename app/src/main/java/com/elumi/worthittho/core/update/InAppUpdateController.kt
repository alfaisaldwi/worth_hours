package com.elumi.worthittho.core.update

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InAppUpdateController(
    activity: ComponentActivity,
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity),
) : DefaultLifecycleObserver {

    private val _updateDownloaded = MutableStateFlow(false)
    val updateDownloaded: StateFlow<Boolean> = _updateDownloaded.asStateFlow()

    private var activeUpdateType: Int? = null
    private var dismissedInSession = false

    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            dismissedInSession = true
        }
        activeUpdateType = null
    }

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> _updateDownloaded.value = true
            InstallStatus.INSTALLED,
            InstallStatus.FAILED,
            InstallStatus.CANCELED -> _updateDownloaded.value = false
            else -> Unit
        }
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        appUpdateManager.registerListener(installListener)
    }

    override fun onResume(owner: LifecycleOwner) {
        checkForUpdates()
    }

    override fun onStop(owner: LifecycleOwner) {
        appUpdateManager.unregisterListener(installListener)
    }

    fun checkForUpdates(forcePrompt: Boolean = false) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            when {
                info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                    activeUpdateType = AppUpdateType.IMMEDIATE
                    appUpdateManager.startUpdateFlowForResult(
                        info,
                        launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                    )
                }
                info.installStatus() == InstallStatus.DOWNLOADED -> {
                    _updateDownloaded.value = true
                }
                info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && (!dismissedInSession || forcePrompt) -> {
                    val updateType = when {
                        info.updatePriority() >= IMMEDIATE_PRIORITY_THRESHOLD &&
                            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                        info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                        else -> null
                    }
                    if (updateType != null) {
                        activeUpdateType = updateType
                        appUpdateManager.startUpdateFlowForResult(
                            info,
                            launcher,
                            AppUpdateOptions.newBuilder(updateType).build(),
                        )
                    }
                }
            }
        }
    }

    fun completeUpdate() {
        _updateDownloaded.value = false
        appUpdateManager.completeUpdate()
    }

    private companion object {
        const val IMMEDIATE_PRIORITY_THRESHOLD = 4
    }
}
