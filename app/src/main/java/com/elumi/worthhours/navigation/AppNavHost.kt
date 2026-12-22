package com.elumi.worthhours.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.elumi.worthhours.core.update.UpdateInstallState
import com.elumi.worthhours.di.AppContainer
import com.elumi.worthhours.feature.calculator.presentation.CalculatorViewModel
import com.elumi.worthhours.feature.pricescan.presentation.ScanResultScreen
import com.elumi.worthhours.feature.profile.presentation.ProfileViewModel
import com.elumi.worthhours.feature.profile.presentation.SetupScreen

@Composable
fun AppNavHost(
    container: AppContainer,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    calculatorLaunch: Int = 0,
    updateInstallState: UpdateInstallState = UpdateInstallState.IDLE,
    onCompleteUpdate: () -> Unit = {},
    onRetryUpdate: () -> Unit = {},
) {
    val nav = rememberNavController()
    val factory = container.viewModelFactory
    val start = remember(container) {
        if (container.profileRepository.profiles.value.isEmpty()) Route.SETUP else Route.MAIN
    }
    LaunchedEffect(calculatorLaunch) {
        if (calculatorLaunch > 0 && nav.currentDestination?.route != Route.MAIN) {
            nav.navigate(Route.MAIN) { popUpTo(Route.MAIN) { inclusive = false }; launchSingleTop = true }
        }
    }

    NavHost(nav, startDestination = start) {
        composable(Route.SETUP) {
            val vm: ProfileViewModel = viewModel(factory = factory)
            SetupScreen(
                initial = null, askName = false, onCancel = null, newId = vm::newId,
                onSave = {
                    vm.save(it)
                    nav.navigate(Route.MAIN) { popUpTo(Route.SETUP) { inclusive = true } }
                },
            )
        }
        composable(Route.MAIN) {
            MainScreen(
                factory = factory,
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
                languageCode = languageCode,
                onLanguageChange = onLanguageChange,
                calculatorLaunch = calculatorLaunch,
                updateInstallState = updateInstallState,
                onCompleteUpdate = onCompleteUpdate,
                onRetryUpdate = onRetryUpdate,
                onEditProfile = { nav.navigate(Route.editProfile(it)) },
                onScanStarted = { nav.navigate(Route.SCAN) { launchSingleTop = true } },
            )
        }
        composable(
            Route.EDIT_PROFILE,
            arguments = listOf(navArgument(Route.ARG_PROFILE_ID) { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) { entry ->
            val vm: ProfileViewModel = viewModel(factory = factory)
            SetupScreen(
                initial = vm.find(entry.arguments?.getString(Route.ARG_PROFILE_ID)), askName = true,
                onSave = { vm.save(it); nav.popBackStack() },
                onCancel = { nav.popBackStack() }, newId = vm::newId,
            )
        }
        composable(Route.SCAN) { entry ->
            val parent = remember(entry) { nav.getBackStackEntry(Route.MAIN) }
            val vm: CalculatorViewModel = viewModel(viewModelStoreOwner = parent, factory = factory)
            val scan = vm.state.collectAsStateWithLifecycle().value.scan
            LaunchedEffect(scan == null) { if (scan == null) nav.popBackStack() }
            if (scan != null) ScanResultScreen(scan, vm::pickPrice, vm::rejectMain, vm::dismissScan)
        }
    }
}
