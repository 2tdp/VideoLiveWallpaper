package com.datnt.videolivewallpapermaker

import android.app.Activity
import android.content.ContentUris
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import com.datnt.videolivewallpapermaker.model.BucketPictureModel
import com.datnt.videolivewallpapermaker.model.BucketVideoModel
import com.datnt.videolivewallpapermaker.model.PicModel
import com.datnt.videolivewallpapermaker.model.VideoModel
import java.util.ArrayList

object Data {

    //Video
    private val EXTERNAL_COLUMNS_VIDEO = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.TITLE,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Video.Media.ARTIST,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.SIZE,
        MediaStore.Video.Media.ALBUM,
        MediaStore.Video.Media.DATA
    )

    private val EXTERNAL_COLUMNS_VIDEO_API_Q = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.TITLE,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Video.Media.ARTIST,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.SIZE,
        MediaStore.Video.Media.ALBUM,
        MediaStore.Video.Media.DATA
    )

    //Picture
    private val EXTERNAL_COLUMNS_PIC = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.TITLE,
        MediaStore.Images.Media.DATE_ADDED,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Images.Media.HEIGHT,
        MediaStore.Images.Media.WIDTH,
        MediaStore.Images.Media.SIZE,
        MediaStore.Images.Media.DATA
    )

    private val EXTERNAL_COLUMNS_PIC_API_Q = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.TITLE,
        MediaStore.Images.Media.DATE_ADDED,
        MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Images.Media.HEIGHT,
        MediaStore.Images.Media.WIDTH,
        MediaStore.Images.Media.SIZE,
        MediaStore.Images.Media.DATA
    )

    @JvmStatic
    fun getBucketVideoList(): ArrayList<BucketVideoModel> {
        val lstBucket = ArrayList<BucketVideoModel>()
        val contentUri: Uri
        val columns: Array<String>

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentUri = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            columns = EXTERNAL_COLUMNS_VIDEO_API_Q
        } else {
            contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            columns = EXTERNAL_COLUMNS_VIDEO
        }

        val retriever = MediaMetadataRetriever()
        try {
            MyApp.ctx.contentResolver.query(
                contentUri,
                columns,
                null,
                null,
                MediaStore.Video.Media.DEFAULT_SORT_ORDER
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                val bucketColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.ARTIST)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.ALBUM)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getString(idColumn)
                    val title = cursor.getString(titleColumn)
                    val bucket = cursor.getString(bucketColumn)
                    val artist = cursor.getString(artistColumn)
                    val duration = cursor.getString(durationColumn)
                    val size = cursor.getString(sizeColumn)
                    val album = cursor.getString(albumColumn)
                    val data = cursor.getString(dataColumn)

                    val videoContentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id.toLong())

                    try {
                        retriever.setDataSource(MyApp.ctx, videoContentUri)
                    } catch (e: RuntimeException) {
                        e.printStackTrace()
                    }
                    val ratio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    Log.d("2tdp", "getBucketVideoList: $ratio")

                    var check = false
                    if (lstBucket.isEmpty()) {
                        val lstVideo = ArrayList<VideoModel>()
                        lstVideo.add(VideoModel(id, title, artist, duration, size, album, data, videoContentUri.toString(), ratio, false))
                        lstBucket.add(BucketVideoModel(lstVideo, bucket ?: ""))
                    } else {
                        for (i in lstBucket.indices) {
                            if (bucket == null) {
                                lstBucket[i].lstVid.add(VideoModel(id, title, artist, duration, size, album, data, videoContentUri.toString(), ratio, false))
                                check = true
                                break
                            }
                            if (bucket == lstBucket[i].bucket) {
                                lstBucket[i].lstVid.add(VideoModel(id, title, artist, duration, size, album, data, videoContentUri.toString(), ratio, false))
                                check = true
                                break
                            }
                        }
                        if (!check) {
                            val lstVideo = ArrayList<VideoModel>()
                            lstVideo.add(VideoModel(id, title, artist, duration, size, album, data, videoContentUri.toString(), ratio, false))
                            lstBucket.add(BucketVideoModel(lstVideo, bucket))
                        }
                    }
                }
            }
        } finally {
            try {
                retriever.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return lstBucket
    }

    @JvmStatic
    fun getBucketPictureList(): ArrayList<BucketPictureModel> {
        val lstBucket = ArrayList<BucketPictureModel>()
        val contentUri: Uri
        val columns: Array<String>

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentUri = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            columns = EXTERNAL_COLUMNS_PIC_API_Q
        } else {
            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            columns = EXTERNAL_COLUMNS_PIC
        }

        MyApp.ctx.contentResolver.query(
            contentUri,
            columns,
            null,
            null,
            MediaStore.Images.Media.DEFAULT_SORT_ORDER
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.TITLE)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val bucketColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val heightColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)

            while (cursor.moveToNext()) {
                val id = cursor.getString(idColumn)
                val title = cursor.getString(titleColumn)
                val date = cursor.getString(dateColumn)
                val bucket = cursor.getString(bucketColumn)
                val height = cursor.getString(heightColumn)
                val width = cursor.getString(widthColumn)
                val size = cursor.getString(sizeColumn)
                val data = cursor.getString(dataColumn)

                val pictureContentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toLong())

                var check = false
                if (lstBucket.isEmpty()) {
                    val lstPic = ArrayList<PicModel>()
                    lstPic.add(PicModel(id, title, date, bucket ?: "", height, width, size, data, pictureContentUri.toString(), false))
                    lstBucket.add(BucketPictureModel(lstPic, bucket ?: ""))
                } else {
                    for (i in lstBucket.indices) {
                        if (bucket == null) {
                            lstBucket[i].lstPic.add(PicModel(id, title, date, "", height, width, size, data, pictureContentUri.toString(), false))
                            check = true
                            break
                        }
                        if (bucket == lstBucket[i].bucket) {
                            lstBucket[i].lstPic.add(PicModel(id, title, date, bucket, height, width, size, data, pictureContentUri.toString(), false))
                            check = true
                            break
                        }
                    }
                    if (!check) {
                        val lstPic = ArrayList<PicModel>()
                        lstPic.add(PicModel(id, title, date, bucket, height, width, size, data, pictureContentUri.toString(), false))
                        lstBucket.add(BucketPictureModel(lstPic, bucket))
                    }
                }
            }
        }
        return lstBucket
    }
}
