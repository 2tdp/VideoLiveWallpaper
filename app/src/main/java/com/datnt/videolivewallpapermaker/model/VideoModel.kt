package com.datnt.videolivewallpapermaker.model

import java.io.Serializable

data class VideoModel(
    var id: String?,
    var name: String?,
    var artist: String?,
    var duration: String?,
    var size: String?,
    var album: String?,
    var path: String?,
    var uri: String?,
    var ratio: String?,
    var isCheck: Boolean
) : Serializable
