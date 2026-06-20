package com.datnt.videolivewallpapermaker.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.datnt.videolivewallpapermaker.MainActivity
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.databinding.SplashActivityBinding
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager

class SplashActivity : BaseActivity<SplashActivityBinding>(SplashActivityBinding::inflate) {

    override fun setUp() {
        Glide.with(this)
            .asGif()
            .load(R.drawable.splash)
            .into(binding.ivLoading)

        firstInstall()
    }

    private fun firstInstall() {
        if (!DataLocalManager.getFirstInstall("first")) {
            DataLocalManager.setFirstInstall("first", true)
            DataLocalManager.setOption("default", "sort")
            DataLocalManager.setOption("5000", "timeSlide")
            DataLocalManager.setCheck("slideShow", true)
        }
    }

    override fun onResume() {
        super.onResume()

        val handler = Handler(Looper.getMainLooper())
        handler.postDelayed({
            val hasPermissions = checkPermissions()
            val intent = if (hasPermissions) {
                Intent(this@SplashActivity, MainActivity::class.java)
            } else {
                Intent(this@SplashActivity, RequestPermissionActivity::class.java)
            }
            startActivity(intent)
            finish()
        }, 3000)
    }

    private fun checkPermissions(): Boolean {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED
            }
            else -> {
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}
