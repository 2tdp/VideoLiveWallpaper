package com.datnt.videolivewallpapermaker.callback

interface ICallBackSelected {
    fun selected(selected: Int)
    fun onLongClick(click: Boolean, position: Int)
}
