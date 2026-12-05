package com.roomieo.app

import android.app.Application
import com.roomieo.app.core.di.AppContainer

class RoomieoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
