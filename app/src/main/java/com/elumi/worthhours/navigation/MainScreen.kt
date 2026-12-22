package com.elumi.worthhours.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elumi.worthhours.R
import com.elumi.worthhours.core.designsystem.Bg
import com.elumi.worthhours.core.designsystem.BottomNav
import com.elumi.worthhours.core.update.UpdateInstallState
import com.elumi.worthhours.feature.calculator.presentation.CalculatorScreen
import com.elumi.worthhours.feature.calculator.presentation.CalculatorViewModel
import com.elumi.worthhours.feature.history.presentation.HistoryScreen
import com.elumi.worthhours.feature.history.presentation.HistoryViewModel
import com.elumi.worthhours.feature.history.presentation.SavingsScreen
import com.elumi.worthhours.feature.profile.presentation.ProfileViewModel
import com.elumi.worthhours.feature.profile.presentation.SettingsScreen

@Composable
fun MainScreen(
    factory: ViewModelProvider.Factory,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    calculatorLaunch: Int = 0,
    updateInstallState: UpdateInstallState = UpdateInstallState.IDLE,
    onCompleteUpdate: () -> Unit = {},
    onRetryUpdate: () -> Unit = {},
    onEditProfile: (String?) -> Unit,
    onScanStarted: () -> Unit,
) {
    val calcVm: CalculatorViewModel = viewModel(factory = factory)
    val historyVm: HistoryViewModel = viewModel(factory = factory)
    val profileVm: ProfileViewModel = viewModel(factory = factory)
    val calc by calcVm.state.collectAsStateWithLifecycle()
    val history by historyVm.state.collectAsStateWithLifecycle()
    val profiles by profileVm.profiles.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(calculatorLaunch) { if (calculatorLaunch > 0) tab = 0 }
    val snack = remember { SnackbarHostState() }
    val updateMessage = stringResource(R.string.update_downloaded)
    val restartLabel = stringResource(R.string.restart)
    val installingMessage = stringResource(R.string.update_installing)
    val failedMessage = stringResource(R.string.update_install_failed)
    val retryLabel = stringResource(R.string.retry)

    LaunchedEffect(calc.scan != null) { if (calc.scan != null) onScanStarted() }
    LaunchedEffect(updateInstallState, updateMessage, restartLabel, installingMessage, failedMessage, retryLabel) {
        when (updateInstallState) {
            UpdateInstallState.DOWNLOADED -> {
                val result = snack.showSnackbar(
                    message = updateMessage,
                    actionLabel = restartLabel,
                    duration = SnackbarDuration.Indefinite,
                )
                if (result == SnackbarResult.ActionPerformed) onCompleteUpdate()
            }
            UpdateInstallState.INSTALLING -> snack.showSnackbar(
                message = installingMessage,
                duration = SnackbarDuration.Indefinite,
            )
            UpdateInstallState.FAILED -> {
                val result = snack.showSnackbar(
                    message = failedMessage,
                    actionLabel = retryLabel,
                    duration = SnackbarDuration.Indefinite,
                )
                if (result == SnackbarResult.ActionPerformed) onRetryUpdate()
            }
            UpdateInstallState.IDLE -> Unit
        }
    }

    Scaffold(
        containerColor = Bg, contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = { BottomNav(tab) { tab = it } },
    ) { inner ->
        Box(Modifier.padding(inner).consumeWindowInsets(inner)) {
            when (tab) {
                0 -> CalculatorScreen(calc, snack, calcVm::onPrice, calcVm::onName, calcVm::record, calcVm::onPhoto, calcVm::selectProfile)
                1 -> HistoryScreen(history, historyVm::resolve)
                2 -> SavingsScreen(history, historyVm::resolve)
                else -> SettingsScreen(
                    profiles = profiles,
                    onUse = profileVm::setActive,
                    onEdit = { onEditProfile(it?.id) },
                    darkMode = darkMode,
                    onDarkModeChange = onDarkModeChange,
                    languageCode = languageCode,
                    onLanguageChange = onLanguageChange,
                )
            }
        }
    }
}
