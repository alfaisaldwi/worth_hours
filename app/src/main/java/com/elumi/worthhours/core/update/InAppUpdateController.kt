package com.elumi.worthhours.core.update

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult as PlayActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class UpdateInstallState {
    IDLE,
    DOWNLOADED,
    INSTALLING,
    FAILED,
}

class InAppUpdateController(
    activity: ComponentActivity,
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity),
) : DefaultLifecycleObserver {

    private val _installState = MutableStateFlow(UpdateInstallState.IDLE)
    val installState: StateFlow<UpdateInstallState> = _installState.asStateFlow()

    private var activeUpdateType: Int? = null
    private var dismissedInSession = false

    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            dismissedInSession = true
            Log.w(TAG, "Update flow ended with result code ${result.resultCode}")
            if (result.resultCode == PlayActivityResult.RESULT_IN_APP_UPDATE_FAILED) {
                _installState.value = UpdateInstallState.FAILED
            }
        }
        activeUpdateType = null
    }

    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADED -> {
                if (_installState.value != UpdateInstallState.INSTALLING) {
                    _installState.value = UpdateInstallState.DOWNLOADED
                }
            }
            InstallStatus.INSTALLING -> _installState.value = UpdateInstallState.INSTALLING
            InstallStatus.INSTALLED -> _installState.value = UpdateInstallState.IDLE
            InstallStatus.FAILED -> {
                Log.w(TAG, "Update installation failed with error code ${state.installErrorCode()}")
                _installState.value = UpdateInstallState.FAILED
            }
            InstallStatus.CANCELED -> {
                _installState.value = if (_installState.value == UpdateInstallState.INSTALLING) {
                    UpdateInstallState.FAILED
                } else UpdateInstallState.IDLE
            }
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
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        if (activeUpdateType == null) launchUpdate(info, AppUpdateType.IMMEDIATE)
                    }
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _installState.value = if (_installState.value == UpdateInstallState.INSTALLING) {
                            UpdateInstallState.FAILED
                        } else if (_installState.value == UpdateInstallState.FAILED) {
                            UpdateInstallState.FAILED
                        } else UpdateInstallState.DOWNLOADED
                    }
                    info.installStatus() == InstallStatus.DOWNLOADING ||
                        info.installStatus() == InstallStatus.PENDING ||
                        info.installStatus() == InstallStatus.INSTALLING -> Unit
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        activeUpdateType == null && (!dismissedInSession || forcePrompt) -> {
                        val updateType = when {
                            info.updatePriority() >= IMMEDIATE_PRIORITY_THRESHOLD &&
                                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
                            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
                            else -> null
                        }
                        if (updateType != null) launchUpdate(info, updateType)
                    }
                    else -> {
                        if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE ||
                            _installState.value != UpdateInstallState.FAILED
                        ) _installState.value = UpdateInstallState.IDLE
                    }
                }
            }
            .addOnFailureListener { error -> Log.w(TAG, "Could not check for updates", error) }
    }

    fun retryUpdate() {
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    completeUpdate()
                } else {
                    _installState.value = UpdateInstallState.IDLE
                    checkForUpdates(forcePrompt = true)
                }
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "Could not retry update", error)
                _installState.value = UpdateInstallState.FAILED
            }
    }

    fun completeUpdate() {
        if (_installState.value != UpdateInstallState.DOWNLOADED &&
            _installState.value != UpdateInstallState.FAILED
        ) return

        _installState.value = UpdateInstallState.INSTALLING
        appUpdateManager.completeUpdate()
            .addOnFailureListener { error ->
                Log.e(TAG, "Could not start installing the downloaded update", error)
                _installState.value = UpdateInstallState.FAILED
            }
    }

    private fun launchUpdate(
        info: com.google.android.play.core.appupdate.AppUpdateInfo,
        type: Int,
    ) {
        val started = runCatching {
            appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(type).build(),
            )
        }.onFailure { Log.e(TAG, "Could not start update flow", it) }.getOrDefault(false)
        if (started) {
            activeUpdateType = type
            _installState.value = UpdateInstallState.IDLE
        } else {
            dismissedInSession = true
            _installState.value = UpdateInstallState.FAILED
            Log.w(TAG, "Update flow was not started")
        }
    }

    private companion object {
        const val TAG = "InAppUpdate"
        const val IMMEDIATE_PRIORITY_THRESHOLD = 4
    }
}
