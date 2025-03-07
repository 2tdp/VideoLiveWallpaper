package com.datnt.videolivewallpapermaker;

import android.app.Application;

import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

public class MyApp extends Application {

    @Override
    public void onCreate() {
        DataLocalManager.init(getApplicationContext());

        super.onCreate();
    }
}
