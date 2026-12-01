package com.dsalazar.holocron

import android.app.Application
import com.dsalazar.holocron.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}