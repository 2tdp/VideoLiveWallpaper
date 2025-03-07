package com.datnt.videolivewallpapermaker;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.datnt.videolivewallpapermaker.activity.SettingsActivity;
import com.datnt.videolivewallpapermaker.adapter.ViewPagerAddFragmentsAdapter;
import com.datnt.videolivewallpapermaker.fragment.BucketPictureFragment;
import com.datnt.videolivewallpapermaker.fragment.BucketVideoFragment;
import com.datnt.videolivewallpapermaker.service.MyWallpaperService;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    private ViewPagerAddFragmentsAdapter viewPagerAdapter;
    private BucketPictureFragment picFragment;
    private BucketVideoFragment bucketVideoFragment;

    private TabLayout tabLayout;
    private ViewPager2 viewPager2;

    private ImageView ivToolbar;
    private LinearLayout llSettings, llRateApp, llFeedBack, llShare, llMoreApp, llPP;

    private Toolbar toolbar;
    private DrawerLayout dlHome;
    private int exit = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.setStatusBarTransparent(this);
        setContentView(R.layout.activity_main);

        init();
    }

    private void init() {
        toolbar = findViewById(R.id.tbHome);
        dlHome = findViewById(R.id.dlHome);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager2 = findViewById(R.id.viewPager);
        ivToolbar = findViewById(R.id.ivToolbar);
        llSettings = findViewById(R.id.llSettings);
        llRateApp = findViewById(R.id.llRateApp);
        llFeedBack = findViewById(R.id.llFeedback);
        llShare = findViewById(R.id.llShare);
        llMoreApp = findViewById(R.id.llMoreApp);
        llPP = findViewById(R.id.llPrivacyPolicy);

        // toolBar
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(MainActivity.this, dlHome, toolbar, R.string.navigation_open, R.string.navigation_close);

        ivToolbar = findViewById(R.id.ivToolbar);
        ivToolbar.setOnClickListener(v -> {
            if (dlHome.isDrawerVisible(GravityCompat.START)) {
                dlHome.closeDrawer(GravityCompat.START);
            } else {
                dlHome.openDrawer(GravityCompat.START);
            }
        });

        dlHome.addDrawerListener(toggle);
        toggle.syncState();

        tabLayoutView();
        navigationView();
    }

    private void tabLayoutView() {
        viewPagerAdapter = new ViewPagerAddFragmentsAdapter(getSupportFragmentManager(), getLifecycle());

        bucketVideoFragment = new BucketVideoFragment(this);
        picFragment = new BucketPictureFragment(this);

        viewPagerAdapter.addFrag(bucketVideoFragment);
        viewPagerAdapter.addFrag(picFragment);

        viewPager2.setAdapter(viewPagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.video);
                    break;
                case 1:
                    tab.setText(R.string.picture);
                    break;
            }
        }).attach();
    }


    private void navigationView() {
        Timer timer = new Timer();

        llSettings.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                    startActivity(intent);
                }
            }, 200);

        });

        llRateApp.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                    startActivity(intent);
                }
            }, 200);
        });

        llFeedBack.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    sendFeedback(MainActivity.this, "");
                }
            }, 200);
        });

        llShare.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    shareApp(MainActivity.this);
                }
            }, 200);
        });

        llMoreApp.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    moreApps(MainActivity.this);
                }
            }, 200);
        });

        llPP.setOnClickListener(view -> {
            dlHome.closeDrawer(GravityCompat.START);
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    privacyApp(MainActivity.this);
                }
            }, 200);
        });
    }

    private void shareApp(Context context) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Wallpaper Maker");
            String shareMessage = "Let me recommend you this application\nDownload now:\n\n";
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + getPackageName();
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            context.startActivity(Intent.createChooser(shareIntent, "choose one"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendFeedback(Context context, String content) {
        Intent selectorIntent = new Intent(Intent.ACTION_SENDTO);
        selectorIntent.setData(Uri.parse("mailto:"));

        final Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"tatcachilathuthach92@gmail.com"});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "My Ringtone feedback");
        emailIntent.putExtra(Intent.EXTRA_TEXT, "The email body...");
        emailIntent.setSelector(selectorIntent);
        try {
            context.startActivity(Intent.createChooser(emailIntent, "Send email..."));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(context, "No email clients installed.", Toast.LENGTH_SHORT).show();
        }
    }

    public void moreApps(Context context) {
        final String devName = "REMI Studio";
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=pub:" + devName)));
        } catch (android.content.ActivityNotFoundException anfe) {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/search?q=pub:" + devName)));
        }
    }

    public void privacyApp(Context context) {
        final String linkPrivacy = "https://myweatherforecastandwidget.blogspot.com/";
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(linkPrivacy));
        startActivity(browserIntent);
    }

    @Override
    public void onBackPressed() {
        if (dlHome.isDrawerVisible(GravityCompat.START)) {
            dlHome.closeDrawer(GravityCompat.START);
        } else {
            if (exit != 0) {
                exit = 0;
                super.onBackPressed();
            } else {
                Toast.makeText(this, R.string.toast_exit, Toast.LENGTH_SHORT).show();
                exit++;
                Timer timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        exit = 0;
                    }
                }, 1000);
            }
        }
    }
}