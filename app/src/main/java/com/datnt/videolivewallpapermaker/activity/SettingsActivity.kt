package com.datnt.videolivewallpapermaker.activity

import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.databinding.ActivitySettingsBinding
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager

class SettingsActivity : BaseActivity<ActivitySettingsBinding>(ActivitySettingsBinding::inflate) {

    override fun setUp() {
        init()
        checkSwitch()
    }

    private fun checkSwitch() {
        binding.scSlideShow.isChecked = DataLocalManager.getCheck("slideShow")
        binding.scSlideByHand.isChecked = DataLocalManager.getCheck("slideByHand")
    }

    private fun init() {
        binding.ivBack.setOnClickListener { onBackPressed() }

        binding.rlSlideShow.setOnClickListener { clickSlideShow() }
        binding.rlSlideByHand.setOnClickListener { clickSlideByHand() }

        binding.scSlideShow.setOnCheckedChangeListener { _, isChecked ->
            DataLocalManager.setCheck("slideShow", isChecked)
        }
        binding.scSlideByHand.setOnCheckedChangeListener { _, isChecked ->
            DataLocalManager.setCheck("slideByHand", isChecked)
        }
        binding.rlSlideTime.setOnClickListener { clickSlideTime() }
    }

    private fun clickSlideTime() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_slide_time, null)
        val spinnerTime = view.findViewById<Spinner>(R.id.spinnerTime)
        val tvConfirm = view.findViewById<TextView>(R.id.tvConfirm)

        val dialog = AlertDialog.Builder(this, R.style.SheetDialog).create().apply {
            setView(view)
            show()
        }

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.time_Slide,
            R.layout.spinner_item
        )
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerTime.adapter = adapter

        tvConfirm.setOnClickListener {
            val selectedItem = spinnerTime.selectedItem?.toString() ?: ""
            val milliseconds = when (selectedItem) {
                "5 second" -> "5000"
                "15 second" -> "15000"
                "30 second" -> "30000"
                "1 minute" -> "60000"
                "5 minute" -> "300000"
                "15 minute" -> "900000"
                "30 minute" -> "1800000"
                "60 minute" -> "3600000"
                else -> "5000"
            }
            DataLocalManager.setOption(milliseconds, "timeSlide")
            binding.tvTime.text = selectedItem
            dialog.cancel()
        }
    }

    private fun clickSlideByHand() {
        val nextChecked = !binding.scSlideByHand.isChecked
        binding.scSlideByHand.isChecked = nextChecked
        DataLocalManager.setCheck("slideByHand", nextChecked)
    }

    private fun clickSlideShow() {
        val nextChecked = !binding.scSlideShow.isChecked
        binding.scSlideShow.isChecked = nextChecked
        DataLocalManager.setCheck("slideShow", nextChecked)
    }
}
