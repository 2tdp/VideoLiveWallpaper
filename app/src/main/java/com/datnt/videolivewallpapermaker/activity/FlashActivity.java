package com.datnt.videolivewallpapermaker.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.datnt.videolivewallpapermaker.Data;
import com.datnt.videolivewallpapermaker.MainActivity;
import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.Utils;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.TimerTask;

public class FlashActivity extends AppCompatActivity {

    private ImageView ivLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.flash_activity);

        ivLoading = findViewById(R.id.ivLoading);

        Glide.with(this)
                .asGif()
                .load(R.drawable.splash)
                .into(ivLoading);

        FirstInstall();
    }

    private void FirstInstall() {
        if (!DataLocalManager.getFirstInstall("first")) {
            DataLocalManager.setFirstInstall("first", true);
            DataLocalManager.setOption("default", "sort");
            DataLocalManager.setOption("5000", "timeSlide");
            DataLocalManager.setCheck("slideShow", true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        Handler handler = new Handler();
        handler.postDelayed(new TimerTask() {
            @Override
            public void run() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (ContextCompat.checkSelfPermission(FlashActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                            ContextCompat.checkSelfPermission(FlashActivity.this, Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        Intent intent = new Intent(FlashActivity.this, MainActivity.class);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(FlashActivity.this, RequestPermissionActivity.class);
                        startActivity(intent);
                    }
                } else {
                    if (ContextCompat.checkSelfPermission(FlashActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                            ContextCompat.checkSelfPermission(FlashActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                        Intent intent = new Intent(FlashActivity.this, MainActivity.class);
                        startActivity(intent);
                    } else {
                        Intent intent = new Intent(FlashActivity.this, RequestPermissionActivity.class);
                        startActivity(intent);
                    }
                }
                finish();
            }
        }, 3000);
    }
}
