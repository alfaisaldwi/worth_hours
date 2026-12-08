package com.elumi.worthittho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elumi.worthittho.core.designsystem.Bg
import com.elumi.worthittho.core.designsystem.WorthItThoTheme
import com.elumi.worthittho.core.update.InAppUpdateController
import com.elumi.worthittho.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    private lateinit var updateController: InAppUpdateController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        updateController = InAppUpdateController(this)
        val container = (application as WorthItThoApp).container
        setContent {
            val updateDownloaded by updateController.updateDownloaded.collectAsStateWithLifecycle()
            WorthItThoTheme {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    AppNavHost(
                        container = container,
                        updateDownloaded = updateDownloaded,
                        onCompleteUpdate = updateController::completeUpdate,
                    )
                }
            }
        }
    }
}
