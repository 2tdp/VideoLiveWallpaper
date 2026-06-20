package com.datnt.videolivewallpapermaker.activity.base

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import androidx.viewbinding.ViewBinding
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.callback.ICallBackCheck
import com.datnt.videolivewallpapermaker.databinding.DialogExitAppBinding
import com.datnt.videolivewallpapermaker.databinding.DialogLoadingBinding
import com.datnt.videolivewallpapermaker.databinding.DialogNoNetworkBinding
import com.datnt.videolivewallpapermaker.databinding.DialogUpdateAppBinding
import com.datnt.videolivewallpapermaker.extensions.changeLanguage
import com.datnt.videolivewallpapermaker.extensions.setOnUnDoubleClickListener
import com.datnt.videolivewallpapermaker.extensions.setStatusBarTransparent
import com.datnt.videolivewallpapermaker.extensions.setUpDialog
import com.datnt.videolivewallpapermaker.helpers.CURRENT_LANGUAGE
import com.datnt.videolivewallpapermaker.helpers.TAG
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

@Suppress("DEPRECATION")
abstract class BaseActivity<B : ViewBinding>(
    val bindingFactory: (LayoutInflater) -> B
) : AppCompatActivity(), BaseView, CoroutineScope {

    lateinit var job: Job
    override val coroutineContext: CoroutineContext
        get() = getDispatchers() + job

    val binding: B by lazy { bindingFactory(layoutInflater) }

    var w = 0F

    private var networkDialog: AlertDialog? = null

    private var dialogLoading: AlertDialog? = null
    private lateinit var bindingdialog: DialogLoadingBinding

    private var isShowDialogBack = false

    protected open fun setUp() {}

    protected open fun getDispatchers(): CoroutineContext = Dispatchers.IO + job

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isHideNavigation())
            setStatusBarTransparent(
                this@BaseActivity,
                isVisible(),
                getColorState()[0],
                getColorState()[1]
            )
        else {
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            window.navigationBarColor = "#01ffffff".toColorInt()
            window.statusBarColor = Color.TRANSPARENT
            window.decorView.systemUiVisibility = hideSystemBars()
        }

        setContentView(binding.root)
        w = resources.displayMetrics.widthPixels / 100F
        setUp()
    }

    protected open fun getColorState(): IntArray = intArrayOf(Color.TRANSPARENT, Color.WHITE)

    protected open fun isVisible(): Boolean = true

    protected open fun isHideNavigation(): Boolean = true

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(changeLanguage(newBase, DataLocalManager.getLanguage(CURRENT_LANGUAGE)))
    }

    private fun hideSystemBars(): Int = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)

    override fun onResume() {
        super.onResume()

        // get remote config
        val remoteConfig = Firebase.remoteConfig
        remoteConfig.setConfigSettingsAsync(remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        })
        var remoteUpdate = false
        remoteConfig.fetchAndActivate().addOnCompleteListener(this) { task ->
            if (task.isSuccessful) remoteUpdate = remoteConfig.getBoolean("force_update")
        }

        if (remoteUpdate) checkUpdate()
    }

    fun checkUpdate() {
        //check update is UPDATE_AVAILABLE
        AppUpdateManagerFactory.create(this).appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                showDialogUpdate()
            } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                //CHECK THIS if AppUpdateType.FLEXIBLE, otherwise you can skip
            } else Log.d(TAG, "checkUpdate: ehe")
        }
    }

    private fun showDialogUpdate() {
        val bindingDialog =
            DialogUpdateAppBinding.inflate(LayoutInflater.from(this@BaseActivity), null, false)

        val dialog = AlertDialog.Builder(this@BaseActivity, R.style.SheetDialog).create()
        dialog.setUpDialog(bindingDialog.root, false)

        bindingDialog.root.layoutParams.width = (69.96f * w).toInt()
        bindingDialog.root.layoutParams.height = (84.889f * w).toInt()

        bindingDialog.tvUpdate.setOnUnDoubleClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()))
            } catch (anfe: android.content.ActivityNotFoundException) {
                startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$packageName".toUri()))
            }
        }
    }

    override fun startIntent(nameActivity: String, isFinish: Boolean) {
        val intent = Intent().apply {
            component = ComponentName(this@BaseActivity, nameActivity)
        }
        startActivity(intent, null)
        if (isFinish) this.finish()
    }

    override fun startIntent(intent: Intent, isFinish: Boolean) {
        startActivity(intent, null)
        if (isFinish) this.finish()
    }

    override fun startIntentForResult(
        startForResult: ActivityResultLauncher<Intent>,
        nameActivity: String,
        isFinish: Boolean
    ) {
        startForResult.launch(
            Intent().apply {
                component = ComponentName(this@BaseActivity, nameActivity)
            }, null
        )
        if (isFinish) this.finish()
    }

    override fun startIntentForResult(
        startForResult: ActivityResultLauncher<Intent>,
        intent: Intent,
        isFinish: Boolean
    ) {
        startForResult.launch(intent, null)
        if (isFinish) this.finish()
    }

    fun checkPer(str: List<String>): Boolean {
        if (str[0] == "") return true
        var isCheck = true
        for (i in str) {
            if (ContextCompat.checkSelfPermission(this, i) != PackageManager.PERMISSION_GRANTED)
                isCheck = false
        }

        return isCheck
    }

    fun haveNetworkConnection(): Boolean {
        var haveConnectedWifi = false
        var haveConnectedMobile = false
        val cm =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = cm.allNetworkInfo
        for (ni in netInfo) {
            if (ni.typeName.equals("WIFI", ignoreCase = true))
                if (ni.isConnected) haveConnectedWifi = true
            if (ni.typeName.equals("MOBILE", ignoreCase = true))
                if (ni.isConnected) haveConnectedMobile = true
        }
        return haveConnectedWifi || haveConnectedMobile
    }

    override fun showLoading() {
        showLoading(true)
    }

    private fun initDialog(isCancel: Boolean) {
        val bindingDialog = DialogLoadingBinding.inflate(LayoutInflater.from(this@BaseActivity))

        dialogLoading = AlertDialog.Builder(this@BaseActivity, R.style.SheetDialog).create()
        dialogLoading?.setUpDialog(bindingDialog.root, isCancel)

        bindingDialog.root.layoutParams.width = (73.889f * w).toInt()
    }

    override fun showLoading(cancelable: Boolean) {
        Handler(Looper.getMainLooper()).post {
            if (dialogLoading != null) {
                dialogLoading?.cancel()
                dialogLoading = null
            }
            initDialog(cancelable)
        }
    }

    override fun hideLoading() {
        //cho chắc :(
        Handler(Looper.getMainLooper()).post {
            if (dialogLoading != null && !isFinishing) {
                dialogLoading?.cancel()
                dialogLoading = null
            }
        }
    }

    fun initDialogNetwork() {
        val bindingDialog = DialogNoNetworkBinding.inflate(LayoutInflater.from(this@BaseActivity))

        networkDialog = AlertDialog.Builder(this@BaseActivity, R.style.SheetDialog).create()
        networkDialog?.setUpDialog(bindingDialog.root, false)

        bindingDialog.root.layoutParams.width = (93.33f * w).toInt()

        bindingDialog.tvAction.setOnUnDoubleClickListener {
            hideDialogNetwork()
            startIntent(Intent(Settings.ACTION_WIFI_SETTINGS), false)
        }
    }

    private fun hideDialogNetwork() {
        //cho chắc :(
        Handler(Looper.getMainLooper()).post {
            if (networkDialog != null && !isFinishing) {
                networkDialog?.cancel()
                networkDialog = null
            }
        }
    }


    fun showDialogExit(isCancel: ICallBackCheck) {
        val bindingDialog = DialogExitAppBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this, R.style.SheetDialog).create()
        dialog.setUpDialog(bindingDialog.root, false)
        isShowDialogBack = true

        bindingDialog.root.layoutParams.width = (95.55f * w).toInt()

        bindingDialog.tvStay.setOnUnDoubleClickListener {
            dialog.cancel()
            isCancel.check(true)
        }
        bindingDialog.tvExit.setOnUnDoubleClickListener { finish() }
    }
}
