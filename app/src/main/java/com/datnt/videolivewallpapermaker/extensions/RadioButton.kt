package com.datnt.videolivewallpapermaker.extensions

import android.R
import android.content.res.ColorStateList
import android.widget.RadioButton

fun RadioButton.customState(color: Int, isEnable: Boolean) {
    buttonTintList =
        ColorStateList(
            arrayOf(intArrayOf(-R.attr.state_enabled), intArrayOf(R.attr.state_enabled)),
            intArrayOf(color, color)
        )
    isEnabled = isEnable
}