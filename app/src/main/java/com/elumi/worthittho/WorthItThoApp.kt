package com.elumi.worthittho

import android.app.Application
import com.elumi.worthittho.di.AppContainer

class WorthItThoApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
