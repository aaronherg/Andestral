package com.gooservis.andestral

import android.app.Application
import com.gooservis.andestral.di.initKoin
import com.gooservis.andestral.shared.initSound
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class AndestralApplication : Application() {

    companion object {
        lateinit var instance: AndestralApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        initSound(this)

        initKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@AndestralApplication)
        }
    }
}
