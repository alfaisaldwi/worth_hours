package com.elumi.worthhours

import android.app.Application
import com.elumi.worthhours.di.AppContainer

class WorthItThoApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
