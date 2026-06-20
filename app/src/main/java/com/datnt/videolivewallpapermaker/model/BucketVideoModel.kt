package com.datnt.videolivewallpapermaker.model

import java.io.Serializable
import java.util.ArrayList

data class BucketVideoModel(
    var lstVid: ArrayList<VideoModel>,
    var bucket: String?
) : Serializable
