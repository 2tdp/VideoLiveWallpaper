package com.datnt.videolivewallpapermaker.service

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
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

class MyPictureWallpaperService : WallpaperService() {

    private var lstPic: ArrayList<PicModel> = ArrayList()
    private var mImageWallpaper: Bitmap? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onCreateEngine(): Engine {
        return PictureEngine(this)
    }

    inner class PictureEngine(private val context: Context) : Engine() {
        private var i = 0
        private var runnable: Runnable? = null
        private var surfaceHolder: SurfaceHolder? = null
        private val mHandler = Handler(Looper.getMainLooper())
        private var timer: Timer? = null
        private var timerTask: TimerTask? = null
        private var timePeriod = 0

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            this.surfaceHolder = holder
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            timer = Timer()
            val slideStr = DataLocalManager.getOption("timeSlide")
            timePeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
            lstPic = ArrayList(DataLocalManager.getListPic("lstPicService"))
            showPicture()
            Log.d(TAG, "onSurfaceChanged: ")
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
                    if (message != null) Log.d(TAG, "CreateThread Exception: $message")
                    ex.printStackTrace()
                }
            }
        }

        private fun drawPicture() {
            setImageWallpaperMatrix()
            drawFrameToCanvas()
        }

        private fun drawFrameToCanvas() {
            var mCanvas: Canvas? = null
            try {
                mCanvas = surfaceHolder?.lockCanvas()
                if (mCanvas != null && mImageWallpaper != null) {
                    mCanvas.drawColor(Color.BLACK)
                    mCanvas.drawBitmap(mImageWallpaper!!, 0.0f, 0.0f, null)
                }
            } catch (exc: Exception) {
                Log.d(TAG, "drawFrameToCanvas: " + exc.message)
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

        override fun onVisibilityChanged(visible: Boolean) {
            if (visible) {
                timer = Timer()
                val slideStr = DataLocalManager.getOption("timeSlide")
                timePeriod = if (slideStr.isNotEmpty()) slideStr.toInt() else 5000
                lstPic = ArrayList(DataLocalManager.getListPic("lstPicService"))
                showPicture()
            } else {
                runnable?.let { mHandler.removeCallbacks(it) }
                timer?.purge()
                timer?.cancel()
                timer = null
                timerTask?.cancel()
                timerTask = null
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            runnable?.let { mHandler.removeCallbacks(it) }
            timer?.purge()
            timer?.cancel()
            timer = null
            timerTask?.cancel()
            timerTask = null
        }

        private fun setImageWallpaperMatrix() {
            if (i >= lstPic.size) return
            val uriStr = lstPic[i].uri ?: return
            val uriPicture = Uri.parse(uriStr)
            Log.d(TAG, "setImageWallpaperMatrix: $i")
            if (uriPicture != null) {
                try {
                    @Suppress("DEPRECATION")
                    val sourceBitmap = MediaStore.Images.Media.getBitmap(contentResolver, uriPicture)
                    mImageWallpaper = scaleCenterCrop(sourceBitmap)
                    Log.d(TAG, "setImageWallpaperMatrix: $uriPicture")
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
        Log.d(TAG, "onDestroy: service")
        super.onDestroy()
    }

    companion object {
        private val TAG = MyPictureWallpaperService::class.java.simpleName
    }
}
