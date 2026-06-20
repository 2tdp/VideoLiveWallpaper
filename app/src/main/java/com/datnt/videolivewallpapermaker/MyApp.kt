package com.datnt.videolivewallpapermaker

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlin.div

@HiltAndroidApp
class MyApp : Application() {

    companion object {
        @SuppressLint("StaticFieldLeak")
        lateinit var ctx: Context
            private set

        @SuppressLint("StaticFieldLeak")
        var w = 0f
            private set
    }

    override fun onCreate() {
        super.onCreate()

        DataLocalManager.init(applicationContext)
        FirebaseApp.initializeApp(applicationContext)

        ctx = applicationContext
        w = resources.displayMetrics.widthPixels / 100f
    }
}
