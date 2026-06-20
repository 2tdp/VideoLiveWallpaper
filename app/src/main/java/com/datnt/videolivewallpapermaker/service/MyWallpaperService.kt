package com.datnt.videolivewallpapermaker.service

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.service.wallpaper.WallpaperService
import android.util.DisplayMetrics
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.WindowManager
import com.datnt.videolivewallpapermaker.model.PicModel
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.io.IOException
import java.util.ArrayList
import java.util.Timer
import java.util.TimerTask

class MyWallpaperService : WallpaperService() {

    private var mMediaPlayer: MediaPlayer? = null
    private var lstPic: ArrayList<PicModel> = ArrayList()
    private var mImageWallpaper: Bitmap? = null
    private var videoCheck = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onCreateEngine(): Engine {
        videoCheck = DataLocalManager.getCheck("videoService")
        return WallpaperEngine(this)
    }

    inner class WallpaperEngine(private val context: Context) : Engine() {
        private var i = 0
        private var runnable: Runnable? = null
        private var surfaceHolder: SurfaceHolder? = null
        private var mVisible = false
        private val mHandler = Handler(Looper.getMainLooper())
        private var timer: Timer? = null
        private var timerTask: TimerTask? = null
        private var timePeriod = 0

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            this.surfaceHolder = holder
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            if (!videoCheck) {
                timer = Timer()
                val slideStr = DataLocalManager.getOption("timeSlide")
                timePeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
                lstPic = ArrayList(DataLocalManager.getListPic("lstPicService"))
                showPicture()
            }
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)
        }

        private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                if (DataLocalManager.getCheck("slideByHand")) {
                    if (lstPic.isNotEmpty()) {
                        i++
                        if (i == lstPic.size) {
                            i = 0
                        }
                        drawPicture()
                    }
                }
                return super.onDoubleTap(e)
            }

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                return false
            }
        })

        override fun onVisibilityChanged(visible: Boolean) {
            mVisible = visible
            if (visible) {
                val isVideo = DataLocalManager.getCheck("videoService")
                Log.e("AAA", isVideo.toString())
                if (isVideo != videoCheck) {
                    videoCheck = isVideo
                    if (isVideo) {
                        //clear photo
                        runnable?.let { mHandler.removeCallbacks(it) }
                        timer?.purge()
                        timer?.cancel()
                        timer = null
                        timerTask?.cancel()
                        timerTask = null

                        // khoi tao video
                        showVideo()
                    } else {
                        stopMediaPlayer()
                        timer = Timer()
                        val slideStr = DataLocalManager.getOption("timeSlide")
                        timePeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
                        lstPic = ArrayList(DataLocalManager.getListPic("lstPicService"))
                        showPicture()
                    }
                    return
                }

                if (videoCheck) {
                    runnable?.let { mHandler.removeCallbacks(it) }
                    timer?.purge()
                    timer?.cancel()
                    timer = null
                    timerTask?.cancel()
                    timerTask = null

                    if (mMediaPlayer == null) {
                        showVideo()
                    }
                } else {
                    stopMediaPlayer()
                    timer = Timer()
                    val slideStr = DataLocalManager.getOption("timeSlide")
                    timePeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
                    lstPic = ArrayList(DataLocalManager.getListPic("lstPicService"))
                    showPicture()
                }
            } else {
                if (videoCheck) {
                    mMediaPlayer?.release()
                    mMediaPlayer = null
                } else {
                    runnable?.let { mHandler.removeCallbacks(it) }
                    timer?.purge()
                    timer?.cancel()
                    timer = null
                    timerTask?.cancel()
                    timerTask = null
                }
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            if (mMediaPlayer != null && videoCheck) {
                mMediaPlayer?.isLooping = true
            } else if (!videoCheck) {
                runnable?.let { mHandler.removeCallbacks(it) }
                timer?.purge()
                timer?.cancel()
                timer = null
                timerTask?.cancel()
                timerTask = null
            }
        }

        private fun showVideo() {
            stopMediaPlayer()
            mMediaPlayer = MediaPlayer()
            val uriStr = DataLocalManager.getOption("uriVideo")
            if (uriStr.isNotEmpty()) {
                val uriVideo = Uri.parse(uriStr)
                if (uriVideo != null) {
                    try {
                        mMediaPlayer?.setDataSource(this@MyWallpaperService, uriVideo)
                        mMediaPlayer?.setOnPreparedListener { mp ->
                            mMediaPlayer?.start()
                        }
                        surfaceHolder?.surface?.let { mMediaPlayer?.setSurface(it) }
                        mMediaPlayer?.isLooping = true
                        when (DataLocalManager.getOption("ratioVideo")) {
                            "90", "270" -> mMediaPlayer?.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                            "0", "180" -> mMediaPlayer?.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                        }
                        try {
                            mMediaPlayer?.prepareAsync()
                        } catch (illegalStateException: IllegalStateException) {
                            illegalStateException.printStackTrace()
                        }
                    } catch (exc: Exception) {
                        Log.e("AAA", "showVideo: " + exc.message)
                        exc.printStackTrace()
                    }
                    mMediaPlayer?.setOnErrorListener { mp, what, extra ->
                        Log.d(TAG, "onError: $what-$extra")
                        true
                    }
                }
            }
        }

        private fun stopMediaPlayer() {
            mMediaPlayer?.let {
                try {
                    if (it.isPlaying) {
                        it.stop()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                it.reset()
            }
            mMediaPlayer = null
        }

        private fun showPicture() {
            setTimer(timePeriod)
        }

        private fun setTimer(time: Int) {
            timerTask?.cancel()
            timerTask = object : TimerTask() {
                override fun run() {
                    if (DataLocalManager.getCheck("slideShow")) {
                        runnable?.let { mHandler.post(it) }
                        createRunnable()
                        val slideStr = DataLocalManager.getOption("timeSlide")
                        val nextPeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
                        if (timePeriod != nextPeriod) {
                            timePeriod = nextPeriod
                            setTimer(timePeriod)
                        }
                        Log.d("2tdp", "run: $nextPeriod")
                    }
                }
            }
            timer?.schedule(timerTask, 0, time.toLong())
        }

        private fun createRunnable() {
            runnable = Runnable { taskShow() }
        }

        private fun taskShow() {
            if (lstPic.isNotEmpty()) {
                i++
                if (i >= lstPic.size) {
                    i = 0
                }
                try {
                    drawPicture()
                } catch (ex: Exception) {
                    val message = ex.message
                    if (message != null) Log.d("2tdp", "CreateThread Exception: $message")
                    ex.printStackTrace()
                }
            }
        }

        private fun drawPicture() {
            Log.e("AAA", "drawPicture")
            setImageWallpaperMatrix()
            drawFrameToCanvas()
        }

        private fun drawFrameToCanvas() {
            var mCanvas: Canvas? = null
            try {
                if (mVisible) {
                    mCanvas = surfaceHolder?.lockCanvas()
                    if (mCanvas != null && mImageWallpaper != null) {
                        mCanvas.drawColor(Color.BLACK)
                        mCanvas.drawBitmap(mImageWallpaper!!, 0.0f, 0.0f, null)
                    }
                    Log.d("2tdp", "drawFrameToCanvas: true")
                } else {
                    Log.d("2tdp", "drawFrameToCanvas: false")
                }
            } catch (exc: Exception) {
                Log.d("2tdp", "drawFrameToCanvas: " + exc.message)
            } finally {
                mCanvas?.let { canvas ->
                    surfaceHolder?.let { holder ->
                        try {
                            holder.unlockCanvasAndPost(canvas)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }

        private fun setImageWallpaperMatrix() {
            if (i >= lstPic.size) return
            val uriStr = lstPic[i].uri ?: return
            val uriPicture = Uri.parse(uriStr)
            Log.d("2tdp", "setImageWallpaperMatrix: $i")
            if (uriPicture != null) {
                try {
                    @Suppress("DEPRECATION")
                    val sourceBitmap = MediaStore.Images.Media.getBitmap(contentResolver, uriPicture)
                    mImageWallpaper = scaleCenterCrop(sourceBitmap)
                    Log.d("2tdp", "setImageWallpaperMatrix: $uriPicture")
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }

        fun scaleCenterCrop(source: Bitmap): Bitmap {
            val metrics = DisplayMetrics()
            val mWindowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            @Suppress("DEPRECATION")
            mWindowManager.defaultDisplay.getRealMetrics(metrics)

            val sourceWidth = source.width
            val sourceHeight = source.height

            val xScale = metrics.widthPixels.toFloat() / sourceWidth
            val yScale = metrics.heightPixels.toFloat() / sourceHeight
            val scale = Math.max(xScale, yScale)

            val scaledWidth = scale * sourceWidth
            val scaledHeight = scale * sourceHeight

            val left = (metrics.widthPixels - scaledWidth) / 2
            val top = (metrics.heightPixels - scaledHeight) / 2

            val targetRect = RectF(left, top, left + scaledWidth, top + scaledHeight)

            val dest = Bitmap.createBitmap(metrics.widthPixels, metrics.heightPixels, source.config ?: Bitmap.Config.ARGB_8888)
            val canvas = Canvas(dest)
            canvas.drawBitmap(source, null, targetRect, null)

            return dest
        }
    }

    override fun onDestroy() {
        Log.d("2tdp", "onDestroy: service")
        super.onDestroy()
    }

    companion object {
        private val TAG = MyWallpaperService::class.java.simpleName
    }
}
