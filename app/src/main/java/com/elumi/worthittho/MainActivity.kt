package com.elumi.worthittho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.elumi.worthittho.ui.AppRoot
import com.elumi.worthittho.ui.JamKerjaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { JamKerjaTheme { AppRoot() } }
    }
}
