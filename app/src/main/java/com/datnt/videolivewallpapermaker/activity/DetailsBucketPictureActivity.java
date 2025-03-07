package com.datnt.videolivewallpapermaker.activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.Utils;
import com.datnt.videolivewallpapermaker.adapter.PictureAdapter;
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected;
import com.datnt.videolivewallpapermaker.model.PicModel;
import com.datnt.videolivewallpapermaker.service.MyPictureWallpaperService;
import com.datnt.videolivewallpapermaker.service.MyWallpaperService;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Timer;
import java.util.TimerTask;

public class DetailsBucketPictureActivity extends AppCompatActivity {

    private PictureAdapter pictureAdapter;

    private GridLayoutManager manager;
    private RecyclerView rcvPic;
    private EditText etSearch;
    private TextView tvBucket, tvSet, tvCancel, tvSelected;
    private ImageView ivBack, ivExitSearch, ivMore;
    private CheckBox cbAll;
    private RelativeLayout rlSelected;
    private LinearLayout llSelectAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_bucket_picture);

        init();
    }

    private void init() {
        rcvPic = findViewById(R.id.rcvPic);
        ivBack = findViewById(R.id.ivBack);
        tvBucket = findViewById(R.id.tvBucket);
        etSearch = findViewById(R.id.etSearch);
        ivExitSearch = findViewById(R.id.ivExitSearch);
        ivMore = findViewById(R.id.ivMore);
        rlSelected = findViewById(R.id.rlSelected);
        tvSet = findViewById(R.id.tvAllow);
        tvCancel = findViewById(R.id.tvCancel);
        cbAll = findViewById(R.id.cbAll);
        tvSelected = findViewById(R.id.tvSelected);
        llSelectAll = findViewById(R.id.llSelectAll);

        cbAll.setOnClickListener(v -> clickAll());
        tvSet.setOnClickListener(v -> clickSetWallPager());
        tvCancel.setOnClickListener(v -> cancelSlide());
        ivMore.setOnClickListener(v -> clickMore());
        ivExitSearch.setOnClickListener(v -> etSearch.setText(""));
        ivBack.setOnClickListener(v -> onBackPressed());
        tvBucket.setText(getIntent().getStringExtra("bucket"));

        filterPic();

        pictureAdapter = new PictureAdapter(this, new ICallBackSelected() {
            @Override
            public void selected(int selected) {
                cbAll.setChecked(selected == pictureAdapter.getAllPic().size());
                tvSelected.setText(String.valueOf(selected));
            }

            @Override
            public void onLongClick(boolean click, int position) {
                pictureAdapter.setAllCheck(false, position);
                clickSlide();
            }
        });
        sortListPic();
    }

    private void clickAll() {
        if (cbAll.isChecked()) {
            pictureAdapter.setAllCheck(true, -2);
            tvSelected.setText(String.valueOf(pictureAdapter.getAllPic().size()));
        } else {
            cbAll.setChecked(false);
            pictureAdapter.setAllCheck(false, -2);
            tvSelected.setText("0");
        }
    }

    private void clickSetWallPager() {
        // cai nay la 1 lst anh
        DataLocalManager.setCheck("slideShow", true);
        DataLocalManager.setCheck("videoService", false);
        DataLocalManager.setListPic(pictureAdapter.getSelected(), "lstPicService");
        if (!Utils.isMyServiceRunning(MyPictureWallpaperService.class, this)) {
            Intent mIntent = new Intent();
            mIntent.setAction(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            mIntent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(this, MyPictureWallpaperService.class));
            startActivity(mIntent);
        }
        Toast.makeText(this, "Da click!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @SuppressLint("NonConstantResourceId")
    private void clickMore() {
        Context context = new ContextThemeWrapper(DetailsBucketPictureActivity.this, R.style.myPopup);
        PopupMenu popupMenu = new PopupMenu(context, ivMore, GravityCompat.START);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more_pic, popupMenu.getMenu());
        popupMenu.show();

        popupMenu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case R.id.itSlideShow:
                    clickSlide();
                    break;
                case R.id.itSort:
                    clickSort();
            }
            return false;
        });
    }

    private void clickSlide() {
        ivMore.setVisibility(View.GONE);
        rlSelected.setVisibility(View.VISIBLE);
        llSelectAll.setVisibility(View.VISIBLE);
        pictureAdapter.notifyData();
    }

    public void sortList(ArrayList<PicModel> lstPic) {
        pictureAdapter.setData(lstPic);
        manager = new GridLayoutManager(this, 2);
        rcvPic.setLayoutManager(manager);
        rcvPic.setAdapter(pictureAdapter);
    }

    @SuppressLint("NonConstantResourceId")
    private void clickSort() {
        Timer timer = new Timer();

        View v = LayoutInflater.from(DetailsBucketPictureActivity.this).inflate(R.layout.dialog_sort_picture, null);
        RadioGroup rgSort = v.findViewById(R.id.rgSort);
        RadioButton rbDefault = v.findViewById(R.id.rbDefault);
        RadioButton rbDate = v.findViewById(R.id.rbDate);
        RadioButton rbName = v.findViewById(R.id.rbName);
        RadioButton rbSize = v.findViewById(R.id.rbSize);

        AlertDialog dialog = new AlertDialog.Builder(DetailsBucketPictureActivity.this, R.style.SheetDialog).create();
        dialog.setView(v);
        dialog.show();

        switch (DataLocalManager.getOption("sort")) {
            case "default":
                rbDefault.setChecked(true);
                break;
            case "date":
                rbDate.setChecked(true);
                break;
            case "name":
                rbName.setChecked(true);
                break;
            case "size":
                rbSize.setChecked(true);
                break;
        }

        rgSort.setOnCheckedChangeListener((radioGroup, id) -> {
            switch (id) {
                default:
                    DataLocalManager.setOption("default", "sort");
                    sortListPic();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbDate:
                    DataLocalManager.setOption("date", "sort");
                    sortListPic();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbName:
                    DataLocalManager.setOption("name", "sort");
                    sortListPic();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbSize:
                    DataLocalManager.setOption("size", "sort");
                    sortListPic();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
            }
        });
    }

    private void sortListPic() {
        ArrayList<PicModel> lstPic = DataLocalManager.getListPic("lstPic");

        switch (DataLocalManager.getOption("sort")) {
            case "default":
                sortList(lstPic);
                break;
            case "date":
                Collections.sort(lstPic, (s1, s2) -> s1.getDate_add().compareTo(s2.getDate_add()));
                sortList(lstPic);
                break;
            case "name":
                Collections.sort(lstPic, (s1, s2) -> s1.getTitle().compareTo(s2.getTitle()));
                sortList(lstPic);
                break;
            case "size":
                Collections.sort(lstPic, (s1, s2) -> s1.getSize().compareTo(s2.getSize()));
                sortList(lstPic);
                break;
        }
    }

    private void filterPic() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.toString().isEmpty()) {
                    ivExitSearch.setImageResource(R.drawable.ic_search);
                } else {
                    ivExitSearch.setImageResource(R.drawable.ic_exit);
                }
                pictureAdapter.filter(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable.toString().isEmpty()) {
                    ivExitSearch.setImageResource(R.drawable.ic_search);
                } else {
                    ivExitSearch.setImageResource(R.drawable.ic_exit);
                }
                pictureAdapter.filter(editable.toString());
            }
        });
    }

    private void cancelSlide() {
        tvSelected.setText("");
        cbAll.setChecked(false);
        pictureAdapter.setAllCheck(false, -1);
        rlSelected.setVisibility(View.GONE);
        llSelectAll.setVisibility(View.GONE);
        ivMore.setVisibility(View.VISIBLE);
        pictureAdapter.notifyData();
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}