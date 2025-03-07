package com.datnt.videolivewallpapermaker.fragment;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.datnt.videolivewallpapermaker.Data;
import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.Utils;
import com.datnt.videolivewallpapermaker.adapter.BucketPictureAdapter;
import com.datnt.videolivewallpapermaker.model.BucketPictureModel;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class BucketPictureFragment extends Fragment {

    private Activity activity;
    private BucketPictureAdapter bucketPictureAdapter;

    private GridLayoutManager manager;
    private RecyclerView rcvBucket;
    private TextView tvEmpty;
    private EditText etSearch;
    private ImageView ivExitSearch;
    private ProgressBar progressBar;

    public BucketPictureFragment(Activity activity) {
        this.activity = activity;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bucket_picture_fragment, container, false);

        rcvBucket = view.findViewById(R.id.rcvBucket);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        etSearch = view.findViewById(R.id.etSearch);
        ivExitSearch = view.findViewById(R.id.ivExitSearch);
        progressBar = view.findViewById(R.id.progress_circular);

        progressBar.setVisibility(View.VISIBLE);

        ivExitSearch.setOnClickListener(v -> etSearch.setText(""));

        if (Data.getBucketPictureList(activity).isEmpty()) {
            rcvBucket.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        }

        filterBucket();

        bucketPictureAdapter = new BucketPictureAdapter(activity);

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                activity.runOnUiThread(() -> sortList(Data.getBucketPictureList(activity)));
            }
        }, 1000);

        return view;
    }

    public void sortList(ArrayList<BucketPictureModel> lstBucket) {
        bucketPictureAdapter.setData(lstBucket);
        manager = new GridLayoutManager(activity, 2);
        rcvBucket.setLayoutManager(manager);
        rcvBucket.setAdapter(bucketPictureAdapter);
        progressBar.setVisibility(View.GONE);
    }

    private void filterBucket() {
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
                bucketPictureAdapter.filter(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable.toString().isEmpty()) {
                    ivExitSearch.setImageResource(R.drawable.ic_search);
                } else {
                    ivExitSearch.setImageResource(R.drawable.ic_exit);
                }
                bucketPictureAdapter.filter(editable.toString());
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
