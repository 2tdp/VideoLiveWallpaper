package com.datnt.videolivewallpapermaker.model

import java.io.Serializable

data class PicModel(
    var id: String?,
    var title: String?,
    var date_add: String?,
    var bucket: String?,
    var height: String?,
    var width: String?,
    var size: String?,
    var path: String?,
    var uri: String?,
    var isCheck: Boolean
) : Serializable
