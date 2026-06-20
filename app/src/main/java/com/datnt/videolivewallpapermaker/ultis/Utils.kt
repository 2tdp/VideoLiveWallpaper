package com.datnt.videolivewallpapermaker.ultis

import android.app.Activity
import android.app.ActivityManager
import android.content.Context

object Utils {

    const val VIDEO_WALLPAPER_DATA = "VIDEO_WALLPAPER_DATA"
    const val M_VIDEO_URL = "mVideoUrl"
    const val IS_LOOPING = "isLooping"
    const val MIME_TYPE = "EMPTY"
    const val EMPTY = "EMPTY"

    @JvmStatic
    fun isMyServiceRunning(serviceClass: Class<*>, activity: Activity): Boolean {
        val manager = activity.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }
}