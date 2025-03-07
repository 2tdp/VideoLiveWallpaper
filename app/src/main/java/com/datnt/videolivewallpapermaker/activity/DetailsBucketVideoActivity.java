package com.datnt.videolivewallpapermaker.activity;

import android.annotation.SuppressLint;
import android.content.Context;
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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.adapter.VideoAdapter;
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected;
import com.datnt.videolivewallpapermaker.model.VideoModel;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Timer;
import java.util.TimerTask;

public class DetailsBucketVideoActivity extends AppCompatActivity {

    private VideoAdapter videoAdapter;

    private GridLayoutManager manager;
    private RecyclerView rcvVideo;
    private EditText etSearch;
    private TextView tvBucket;
    private ImageView ivBack, ivExitSearch, ivMore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_bucket_video);

        init();
    }

    private void init() {
        rcvVideo = findViewById(R.id.rcvVideo);
        ivBack = findViewById(R.id.ivBack);
        tvBucket = findViewById(R.id.tvBucket);
        etSearch = findViewById(R.id.etSearch);
        ivExitSearch = findViewById(R.id.ivExitSearch);
        ivMore = findViewById(R.id.ivMore);

        ivMore.setOnClickListener(v -> clickMore());
        ivExitSearch.setOnClickListener(v -> etSearch.setText(""));
        ivBack.setOnClickListener(v -> onBackPressed());
        tvBucket.setText(getIntent().getStringExtra("bucket"));

        filterPic();

        videoAdapter = new VideoAdapter(this, new ICallBackSelected() {
            @Override
            public void selected(int selected) {
            }

            @Override
            public void onLongClick(boolean click, int position) {
            }
        });
        sortListVid();
    }

    @SuppressLint("NonConstantResourceId")
    private void clickMore() {
        Context context = new ContextThemeWrapper(DetailsBucketVideoActivity.this, R.style.myPopup);
        PopupMenu popupMenu = new PopupMenu(context, ivMore, GravityCompat.START);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more_vid, popupMenu.getMenu());
        popupMenu.show();

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.itSort) {
                clickSort();
            }
            return false;
        });
    }

    public void sortList(ArrayList<VideoModel> lstVid) {
        videoAdapter.setData(lstVid);
        manager = new GridLayoutManager(this, 2);
        rcvVideo.setLayoutManager(manager);
        rcvVideo.setAdapter(videoAdapter);
    }

    @SuppressLint("NonConstantResourceId")
    private void clickSort() {
        Timer timer = new Timer();

        View v = LayoutInflater.from(DetailsBucketVideoActivity.this).inflate(R.layout.dialog_sort_video, null);
        RadioGroup rgSort = v.findViewById(R.id.rgSort);
        RadioButton rbDefault = v.findViewById(R.id.rbDefault);
        RadioButton rbDuration = v.findViewById(R.id.rbDuration);
        RadioButton rbName = v.findViewById(R.id.rbName);
        RadioButton rbSize = v.findViewById(R.id.rbSize);

        AlertDialog dialog = new AlertDialog.Builder(DetailsBucketVideoActivity.this, R.style.SheetDialog).create();
        dialog.setView(v);
        dialog.show();

        switch (DataLocalManager.getOption("sort")) {
            case "default":
                rbDefault.setChecked(true);
                break;
            case "duration":
                rbDuration.setChecked(true);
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
                    sortListVid();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbDuration:
                    DataLocalManager.setOption("duration", "sort");
                    sortListVid();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbName:
                    DataLocalManager.setOption("name", "sort");
                    sortListVid();

                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            dialog.cancel();
                        }
                    }, 100);
                    break;
                case R.id.rbSize:
                    DataLocalManager.setOption("size", "sort");
                    sortListVid();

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

    private void sortListVid() {
        ArrayList<VideoModel> lstPic = DataLocalManager.getListVid("lstVid");

        switch (DataLocalManager.getOption("sort")) {
            case "default":
                sortList(lstPic);
                break;
            case "duration":
                Collections.sort(lstPic, (s1, s2) -> s1.getDuration().compareTo(s2.getDuration()));
                sortList(lstPic);
                break;
            case "name":
                Collections.sort(lstPic, (s1, s2) -> s1.getName().compareTo(s2.getName()));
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
                videoAdapter.filter(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable.toString().isEmpty()) {
                    ivExitSearch.setImageResource(R.drawable.ic_search);
                } else {
                    ivExitSearch.setImageResource(R.drawable.ic_exit);
                }
                videoAdapter.filter(editable.toString());
            }
        });
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}