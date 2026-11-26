package com.elumi.worthittho.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elumi.worthittho.AppViewModel
import com.elumi.worthittho.data.Profile
import kotlinx.coroutines.flow.StateFlow

@Composable
fun <T> StateFlow<T>.collectAsStateWithLifecycleCompat(): State<T> = collectAsStateWithLifecycle()

private data class EditTarget(val profile: Profile?)

@Composable
fun AppRoot(vm: AppViewModel = viewModel()) {
    val active by vm.active.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var edit by remember { mutableStateOf<EditTarget?>(null) }
    val snack = remember { SnackbarHostState() }
    val profile = active
    val scan = vm.scan

    Surface(color = Bg) {
        when {
            profile == null ->                       // pertama kali buka: isi data dulu
                SetupScreen(null, false, vm::saveProfile, null, vm::newId)
            edit != null -> {
                BackHandler { edit = null }
                SetupScreen(edit!!.profile, true, { vm.saveProfile(it); edit = null }, { edit = null }, vm::newId)
            }
            scan != null -> ScanResultScreen(vm, scan) { vm.scan = null }
            else -> Scaffold(
                containerColor = Bg, contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snack) },
                bottomBar = { BottomNav(tab) { tab = it } },
            ) { inner ->
                val m = Modifier.padding(inner)
                androidx.compose.foundation.layout.Box(m) {
                    when (tab) {
                        0 -> HomeScreen(vm, profile, snack)
                        1 -> HistoryScreen(vm, profile)
                        2 -> SavingsScreen(vm, profile)
                        else -> SettingsScreen(vm) { edit = EditTarget(it) }
                    }
                }
            }
        }
    }
}
