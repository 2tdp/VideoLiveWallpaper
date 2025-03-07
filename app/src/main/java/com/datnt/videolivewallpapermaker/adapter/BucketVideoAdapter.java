package com.datnt.videolivewallpapermaker.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.activity.DetailsBucketVideoActivity;
import com.datnt.videolivewallpapermaker.model.BucketVideoModel;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;

public class BucketVideoAdapter extends RecyclerView.Adapter<BucketVideoAdapter.BucketHolder> {

    private Activity activity;
    private ArrayList<BucketVideoModel> lstBucket, lstBucketOld;
    private int index = 0;

    public BucketVideoAdapter(Activity activity) {
        this.activity = activity;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(ArrayList<BucketVideoModel> lstBucket) {
        this.lstBucketOld = lstBucket;
        this.lstBucket = new ArrayList<>(lstBucket);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BucketHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BucketHolder(LayoutInflater.from(activity).inflate(R.layout.item_bucket, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BucketHolder holder, int position) {
        BucketVideoModel bucket = lstBucket.get(position);
        if (bucket == null) {
            return;
        }

        Glide.with(activity)
                .load(Uri.parse(bucket.getLstVid().get(index).getUri()))
                .skipMemoryCache(false)
                .placeholder(R.drawable.ic_err_pic)
                .into(holder.ivBucket);

        holder.tvBucket.setText(bucket.getBucket());
        holder.tvQuantity.setText(String.valueOf(bucket.getLstVid().size()));

        holder.onBind(bucket);
    }

    @Override
    public int getItemCount() {
        if (!lstBucket.isEmpty()) {
            return lstBucket.size();
        }
        return 0;
    }

    public class BucketHolder extends RecyclerView.ViewHolder {

        private ImageView ivBucket;
        private TextView tvBucket, tvQuantity;

        public BucketHolder(@NonNull View itemView) {
            super(itemView);

            ivBucket = itemView.findViewById(R.id.ivBucket);
            tvBucket = itemView.findViewById(R.id.tvBucket);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
        }

        private void onBind(BucketVideoModel bucket) {
            ivBucket.setOnClickListener(v -> {
                Intent intent = new Intent(activity, DetailsBucketVideoActivity.class);
                intent.putExtra("bucket", bucket.getBucket());
                activity.startActivity(intent);
                DataLocalManager.setListVid(bucket.getLstVid(), "lstVid");
            });
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String text) {
        lstBucket.clear();
        if (text == null || text.isEmpty()) {
            lstBucket.addAll(lstBucketOld);
        } else {
            for (BucketVideoModel bucketVideoModel : lstBucketOld) {
                if (bucketVideoModel.getBucket().toLowerCase().contains(text.toLowerCase())) {
                    lstBucket.add(bucketVideoModel);
                }
            }
        }
        notifyDataSetChanged();
    }
}
