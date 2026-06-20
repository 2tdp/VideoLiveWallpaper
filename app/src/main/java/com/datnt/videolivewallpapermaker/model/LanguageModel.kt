package com.datnt.videolivewallpapermaker.model

import java.util.Locale

data class LanguageModel(
    val title: String,
    val locale: Locale,
    val isCheck: Boolean = false,
    val code: String = ""
)
