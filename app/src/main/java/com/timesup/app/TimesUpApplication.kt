package com.timesup.app

import android.app.Application
import com.timesup.app.di.AppContainer

class TimesUpApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
