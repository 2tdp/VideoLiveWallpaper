package com.datnt.videolivewallpapermaker.sharePref

import android.content.Context

class MySharedPreferences(private val context: Context) {

    companion object {
        private const val MY_SHARED_PREFERENCE = "MY_SHARED_PREFERENCE"
    }

    fun putBooleanValue(key: String, value: Boolean) {
        val sharedPreferences = context.getSharedPreferences(MY_SHARED_PREFERENCE, Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getBooleanValue(key: String): Boolean {
        val sharedPreferences = context.getSharedPreferences(MY_SHARED_PREFERENCE, Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean(key, false)
    }

    fun putStringwithKey(key: String, value: String) {
        val sharedPreferences = context.getSharedPreferences(MY_SHARED_PREFERENCE, Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getStringwithKey(key: String, value: String): String {
        val sharedPreferences = context.getSharedPreferences(MY_SHARED_PREFERENCE, Context.MODE_PRIVATE)
        return sharedPreferences.getString(key, value) ?: value
    }
}
