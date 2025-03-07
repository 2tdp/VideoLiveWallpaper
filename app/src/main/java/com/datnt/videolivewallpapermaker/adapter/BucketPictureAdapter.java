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
import com.datnt.videolivewallpapermaker.activity.DetailsBucketPictureActivity;
import com.datnt.videolivewallpapermaker.model.BucketPictureModel;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;

public class BucketPictureAdapter extends RecyclerView.Adapter<BucketPictureAdapter.BucketHolder> {

    private Activity activity;
    private ArrayList<BucketPictureModel> lstBucket, lstBucketOld;
    private int index = 0;

    public BucketPictureAdapter(Activity activity) {
        this.activity = activity;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(ArrayList<BucketPictureModel> lstBucket) {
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
        BucketPictureModel bucket = lstBucket.get(position);
        if (bucket == null) {
            return;
        }

        Glide.with(activity)
                .load(Uri.parse(bucket.getLstPic().get(index).getUri()))
                .placeholder(R.drawable.ic_err_pic)
                .skipMemoryCache(false)
                .into(holder.ivBucket);

        holder.tvBucket.setText(bucket.getBucket());
        holder.tvQuantity.setText(String.valueOf(bucket.getLstPic().size()));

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

        private void onBind(BucketPictureModel bucket) {
            ivBucket.setOnClickListener(v -> {
                Intent intent = new Intent(activity, DetailsBucketPictureActivity.class);
                intent.putExtra("bucket", bucket.getBucket());
                activity.startActivity(intent);
                DataLocalManager.setListPic(bucket.getLstPic(), "lstPic");
            });
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String text) {
        lstBucket.clear();
        if (text == null || text.isEmpty()) {
            lstBucket.addAll(lstBucketOld);
        } else {
            for (BucketPictureModel bucketPictureModel : lstBucketOld) {
                if (bucketPictureModel.getBucket().toLowerCase().contains(text.toLowerCase())) {
                    lstBucket.add(bucketPictureModel);
                }
            }
        }
        notifyDataSetChanged();
    }
}
