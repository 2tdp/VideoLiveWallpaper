package com.datnt.videolivewallpapermaker.extensions

import android.graphics.LinearGradient
import android.graphics.Shader
import android.widget.TextView

fun TextView.setGradient(colors: IntArray) {
    paint.shader = LinearGradient(
        0f,
        0f,
        paint.measureText(text.toString()),
        textSize,
        colors, null, Shader.TileMode.CLAMP)
    invalidate()
}