package com.datnt.videolivewallpapermaker.service;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.SurfaceHolder;

import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

public class MyVideoWallpaperService extends WallpaperService {

    private MediaPlayer mMediaPlayer = null;

    @Override
    public Engine onCreateEngine() {
        return new VideoEngine();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    class VideoEngine extends Engine {
        private SurfaceHolder mSurfaceHolder;

        public VideoEngine() {
            super();
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            this.mSurfaceHolder = holder;
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            if (visible) {
                showVideo();
            } else {
                if (mMediaPlayer == null)
                    return;
                if (mMediaPlayer.isPlaying()) {
                    if (mMediaPlayer.isLooping()) {
                        mMediaPlayer.setLooping(false);
                    }
                    mMediaPlayer.stop();
                }
                mMediaPlayer.release();
                mMediaPlayer = null;
            }
        }

        private void showVideo() {
            mMediaPlayer = new MediaPlayer();
            Uri uriVideo = Uri.parse(DataLocalManager.getOption("uriVideo"));
            if (uriVideo != null) {
                try {
                    mMediaPlayer.setDataSource(getApplicationContext(), uriVideo);
                    mMediaPlayer.prepareAsync();
                    mMediaPlayer.setOnPreparedListener(mp -> {
                        if (mSurfaceHolder != null) {
                            mp.setSurface(mSurfaceHolder.getSurface());
                            mp.setLooping(true);
                            switch (DataLocalManager.getOption("ratioVideo")) {
                                case "90":
                                case "270":
                                    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT);
                                    break;
                                case "0":
                                case "180":
                                    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                                    break;
                            }
                            mp.start();
                        }
                    });

                    mMediaPlayer.setOnErrorListener((mp, what, extra) -> {
                        Log.d("2tdp", "onError: " + what + "-" + extra);
                        return false;
                    });
                } catch (Exception exc) {
                    exc.printStackTrace();
                }
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            if (mMediaPlayer != null) {
                mMediaPlayer.setLooping(true);
            }
        }
    }

    public void stopService() {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}