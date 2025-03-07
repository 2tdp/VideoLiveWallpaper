package com.datnt.videolivewallpapermaker.activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.Utils;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

public class SettingsActivity extends AppCompatActivity {

    private RelativeLayout rlSlideTime, rlSlideShow, rlSlideByHand;
    private SwitchCompat scSlideShow, scSlideByHand;
    private ImageView ivBack;
    private TextView tvTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.setStatusBarTransparent(this);
        setContentView(R.layout.activity_settings);

        init();

        checkSwitch();
    }

    private void checkSwitch() {
        scSlideShow.setChecked(DataLocalManager.getCheck("slideShow"));
        scSlideByHand.setChecked(DataLocalManager.getCheck("slideByHand"));
    }

    private void init() {
        ivBack = findViewById(R.id.ivBack);
        tvTime = findViewById(R.id.tvTime);
        rlSlideTime = findViewById(R.id.rlSlideTime);
        rlSlideShow = findViewById(R.id.rlSlideShow);
        rlSlideByHand = findViewById(R.id.rlSlideByHand);
        scSlideShow = findViewById(R.id.scSlideShow);
        scSlideByHand = findViewById(R.id.scSlideByHand);

        ivBack.setOnClickListener(v -> onBackPressed());

        rlSlideShow.setOnClickListener(v -> clickSlideShow());
        rlSlideByHand.setOnClickListener(v -> clickSlideByHand());
        scSlideShow.setOnCheckedChangeListener((buttonView, isChecked) -> {
            DataLocalManager.setCheck("slideShow", isChecked);
        });
        scSlideByHand.setOnCheckedChangeListener((buttonView, isChecked) -> DataLocalManager.setCheck("slideByHand", isChecked));
        rlSlideTime.setOnClickListener(v -> clickSlideTime());
    }

    private void clickSlideTime() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_slide_time, null);
        Spinner spinnerTime = view.findViewById(R.id.spinnerTime);
        TextView tvConfirm = view.findViewById(R.id.tvConfirm);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.SheetDialog).create();
        dialog.setView(view);
        dialog.show();

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.time_Slide, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerTime.setAdapter(adapter);

        tvConfirm.setOnClickListener(v -> {
            switch (spinnerTime.getSelectedItem().toString()) {
                case "5 second":
                    DataLocalManager.setOption("5000", "timeSlide");
                    break;
                case "15 second":
                    DataLocalManager.setOption("15000", "timeSlide");
                    break;
                case "30 second":
                    DataLocalManager.setOption("30000", "timeSlide");
                    break;
                case "1 minute":
                    DataLocalManager.setOption("60000", "timeSlide");
                    break;
                case "5 minute":
                    DataLocalManager.setOption("300000", "timeSlide");
                    break;
                case "15 minute":
                    DataLocalManager.setOption("900000", "timeSlide");
                    break;
                case "30 minute":
                    DataLocalManager.setOption("1800000", "timeSlide");
                    break;
                case "60 minute":
                    DataLocalManager.setOption("3600000", "timeSlide");
                    break;
            }
            tvTime.setText(spinnerTime.getSelectedItem().toString());
            dialog.cancel();
        });
    }

    private void clickSlideByHand() {
        if (scSlideByHand.isChecked()) {
            scSlideByHand.setChecked(false);
            DataLocalManager.setCheck("slideByHand", false);
        } else {
            scSlideByHand.setChecked(true);
            DataLocalManager.setCheck("slideByHand", true);
        }
    }

    private void clickSlideShow() {
        if (scSlideShow.isChecked()) {
            scSlideShow.setChecked(false);
            DataLocalManager.setCheck("slideShow", false);
        } else {
            scSlideShow.setChecked(true);
            DataLocalManager.setCheck("slideShow", true);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}