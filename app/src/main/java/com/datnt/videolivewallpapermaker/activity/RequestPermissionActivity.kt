package com.datnt.videolivewallpapermaker.activity

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.datnt.videolivewallpapermaker.MainActivity
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.databinding.RequestPermissionLayoutBinding
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.MultiplePermissionsListener

class RequestPermissionActivity : BaseActivity<RequestPermissionLayoutBinding>(RequestPermissionLayoutBinding::inflate) {

    override fun setUp() {
        initView()
    }

    private fun initView() {
        binding.tvAllow.setOnClickListener { checkPermission() }
    }

    private fun checkPermission() {
        val intent = Intent(this, MainActivity::class.java)

        val permissions = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                listOf(
                    Manifest.permission.ACCESS_MEDIA_LOCATION,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO
                )
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                listOf(
                    Manifest.permission.ACCESS_MEDIA_LOCATION,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )
            }
            else -> {
                listOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            }
        }

        Dexter.withContext(this)
            .withPermissions(permissions)
            .withListener(object : MultiplePermissionsListener {
                override fun onPermissionsChecked(report: MultiplePermissionsReport) {
                    if (report.areAllPermissionsGranted()) {
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@RequestPermissionActivity,
                            getString(R.string.to_work_needs_access_to_your_audio_files),
                            Toast.LENGTH_LONG
                        ).show()
                        openSettingPermission()
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    list: List<PermissionRequest>,
                    token: PermissionToken
                ) {
                    token.continuePermissionRequest()
                }
            }).check()
    }

    private fun openSettingPermission() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
