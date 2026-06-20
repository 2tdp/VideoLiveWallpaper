package com.datnt.videolivewallpapermaker.model

import java.io.Serializable
import java.util.ArrayList

data class BucketPictureModel(
    var lstPic: ArrayList<PicModel>,
    var bucket: String?
) : Serializable
