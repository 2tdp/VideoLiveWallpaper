package com.datnt.videolivewallpapermaker.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.provider.MediaStore;
import android.service.wallpaper.WallpaperService;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.WindowManager;

import com.datnt.videolivewallpapermaker.model.PicModel;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class MyPictureWallpaperService extends WallpaperService {

    private final String TAG = MyPictureWallpaperService.class.getSimpleName();
    private ArrayList<PicModel> lstPic;
    private Bitmap mImageWallpaper;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public Engine onCreateEngine() {
        return new PictureEngine(this);
    }

    class PictureEngine extends Engine {

        private Context context;

        private int i = 0;
        private Runnable runnable;
        private SurfaceHolder surfaceHolder;
        private final android.os.Handler mHandler = new Handler();
        private Timer timer;
        private TimerTask timerTask;
        private int timePriod;

        public PictureEngine(Context context) {
            super();
            this.context = context;
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            this.surfaceHolder = holder;
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);

            timer = new Timer();
            timePriod = Integer.parseInt(DataLocalManager.getOption("timeSlide"));
            lstPic = new ArrayList<>(DataLocalManager.getListPic("lstPicService"));

            showPicture();
            Log.d(TAG, "onSurfaceChanged: ");
        }

        @Override
        public void onTouchEvent(MotionEvent event) {
            super.onTouchEvent(event);
            gestureDetector.onTouchEvent(event);
        }

        private final GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (DataLocalManager.getCheck("slideByHand")) {
                    if (!lstPic.isEmpty()) {
                        i++;
                        if (i == lstPic.size()) {
                            i = 0;
                        }
                        drawPicture();
                    }
                }
                return super.onDoubleTap(e);
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent event) {

                return false;
            }
        });

        private void showPicture() {
            setTimer(timePriod);
        }

        private void setTimer(int time) {
            if (timerTask != null) {
                timerTask.cancel();
                timerTask = null;
            }
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    if (DataLocalManager.getCheck("slideShow")) {
                        mHandler.post(runnable);
                        createRunnable();
                        if (timePriod != Integer.parseInt(DataLocalManager.getOption("timeSlide"))) {
                            timePriod = Integer.parseInt(DataLocalManager.getOption("timeSlide"));
                            setTimer(timePriod);
                        }
                        Log.d("2tdp", "run: " + Integer.parseInt(DataLocalManager.getOption("timeSlide")));
                    }
                }
            };
            timer.schedule(timerTask, 0, time);
        }

        private void createRunnable() {
            runnable = this::taskShow;
        }

        private void taskShow() {
            if (lstPic != null && !lstPic.isEmpty()) {
                i++;
                if (i >= lstPic.size()) {
                    i = 0;
                }
                try {
                    drawPicture();
                } catch (Exception ex) {
                    String message = ex.getMessage();
                    if (message != null)
                        Log.d(TAG, "CreateThread Exception: " + message);

                    ex.printStackTrace();
                }
            }
        }

        private void drawPicture() {
            setImageWallpaperMatrix();
            drawFrameToCanvas();
        }

        private void drawFrameToCanvas() {
            Canvas mCanvas = null;
            try {
                mCanvas = surfaceHolder.lockCanvas();
                if (mCanvas != null && mImageWallpaper != null) {
                    mCanvas.drawColor(Color.BLACK);
                    mCanvas.drawBitmap(mImageWallpaper, 00.0f, 00.0f, null);
                }
            } catch (Exception exc) {
                Log.d(TAG, "drawFrameToCanvas: " + exc.getMessage());
            } finally {
                if (mCanvas != null && surfaceHolder != null) {
                    surfaceHolder.unlockCanvasAndPost(mCanvas);
                }
            }
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            if (visible) {
                timer = new Timer();
                timePriod = Integer.parseInt(DataLocalManager.getOption("timeSlide"));
                lstPic = new ArrayList<>(DataLocalManager.getListPic("lstPicService"));

                showPicture();
            } else {
                if (runnable != null && timer != null) {
                    mHandler.removeCallbacks(runnable);
                    timer.purge();
                    timer.cancel();
                    timer = null;
                }

                if (timerTask != null) {
                    timerTask.cancel();
                    timerTask = null;
                }
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            if (runnable != null && timer != null) {
                mHandler.removeCallbacks(runnable);
                timer.purge();
                timer.cancel();
                timer = null;
            }

            if (timerTask != null) {
                timerTask.cancel();
                timerTask = null;
            }
        }

        private void setImageWallpaperMatrix() {
            if (i > lstPic.size())
                return;
            Uri uriPicture = Uri.parse(lstPic.get(i).getUri());
            Log.d(TAG, "setImageWallpaperMatrix: " + i);
            if (uriPicture != null) {
                try {
                    mImageWallpaper = scaleCenterCrop(MediaStore.Images.Media.getBitmap(getContentResolver(), uriPicture));
                    Log.d(TAG, "setImageWallpaperMatrix: " + uriPicture);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        public Bitmap scaleCenterCrop(Bitmap source) {

            DisplayMetrics metrics = new DisplayMetrics();
            WindowManager mWindowManager = ((WindowManager) getApplicationContext().getSystemService(WINDOW_SERVICE));
            mWindowManager.getDefaultDisplay().getRealMetrics(metrics);

            int sourceWidth = source.getWidth();
            int sourceHeight = source.getHeight();

            // Compute the scaling factors to fit the new height and width, respectively.
            // To cover the final image, the final scaling will be the bigger of these two.
            float xScale = (float) metrics.widthPixels / (float) sourceWidth;
            float yScale = (float) metrics.heightPixels / (float) sourceHeight;
            float scale = Math.max(xScale, yScale);

            // Now get the size of the source bitmap when scaled
            float scaledWidth = scale * sourceWidth;
            float scaledHeight = scale * sourceHeight;

            // Let's find out the upper left coordinates if the scaled bitmap should be centered in the new size give by the parameters
            float left = (metrics.widthPixels - scaledWidth) / 2;
            float top = (metrics.heightPixels - scaledHeight) / 2;

            // The target rectangle for the new, scaled version of the source bitmap will now be
            RectF targetRect = new RectF(left, top, left + scaledWidth, top + scaledHeight);

            // Finally, we create a new bitmap of the specified size and draw our new, scaled bitmap onto it.
            Bitmap dest = Bitmap.createBitmap(metrics.widthPixels, metrics.heightPixels, source.getConfig());
            Canvas canvas = new Canvas(dest);
            canvas.drawBitmap(source, null, targetRect, null);

            return dest;
        }
    }

    @Override
    public void onDestroy() {
//        unregisterReceiver(mBroadcastReceiver);
        Log.d(TAG, "onDestroy: service");
        super.onDestroy();

    }
}