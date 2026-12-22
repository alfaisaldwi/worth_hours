package com.elumi.worthhours

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elumi.worthhours.core.common.AppLanguage
import com.elumi.worthhours.core.designsystem.Bg
import com.elumi.worthhours.core.designsystem.BrandSplash
import com.elumi.worthhours.core.designsystem.WorthItThoTheme
import com.elumi.worthhours.core.update.InAppUpdateController
import com.elumi.worthhours.navigation.AppNavHost
import com.elumi.worthhours.widget.BeforeBuyingWidget

class MainActivity : ComponentActivity() {
    private lateinit var updateController: InAppUpdateController
    private var calculatorLaunch by mutableIntStateOf(0)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        updateController = InAppUpdateController(this)
        val container = (application as WorthItThoApp).container
        setContent {
            val updateInstallState by updateController.installState.collectAsStateWithLifecycle()
            val darkMode by container.darkMode.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(savedInstanceState == null) }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkMode
                    isAppearanceLightNavigationBars = !darkMode
                }
            }
            WorthItThoTheme(darkMode) {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    if (showSplash) {
                        BrandSplash(darkMode = darkMode) { showSplash = false }
                    } else {
                        AppNavHost(
                            container = container,
                            darkMode = darkMode,
                            onDarkModeChange = container::setDarkMode,
                            languageCode = AppLanguage.selected(this),
                            onLanguageChange = { AppLanguage.apply(this, it) },
                            calculatorLaunch = calculatorLaunch,
                            updateInstallState = updateInstallState,
                            onCompleteUpdate = updateController::completeUpdate,
                            onRetryUpdate = updateController::retryUpdate,
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == BeforeBuyingWidget.ACTION_OPEN_CALCULATOR) calculatorLaunch++
    }
}
