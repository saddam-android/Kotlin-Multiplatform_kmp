package com.logituit.logix.playerkmp

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.logituit.logix.playerkmp.util.initKmpSettings

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize context for platform utilities
        initContext(this)
        initKmpSettings(applicationContext)
        // Initialize LogixPlayerApp with Android context
        //LogixPlayerApp.initializeWithContext(this)
        MobileAds.initialize(this) {}
    }
}