package com.datnt.videolivewallpapermaker.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.datnt.videolivewallpapermaker.R;
import com.datnt.videolivewallpapermaker.Utils;
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected;
import com.datnt.videolivewallpapermaker.model.VideoModel;
import com.datnt.videolivewallpapermaker.service.MyVideoWallpaperService;
import com.datnt.videolivewallpapermaker.service.MyWallpaperService;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoHolder> {

    private Activity activity;
    private ArrayList<VideoModel> lstVideo, lstVideoOld;
    private ICallBackSelected callBackSelected;

    public VideoAdapter(Activity activity, ICallBackSelected callBackSelected) {
        this.activity = activity;
        this.callBackSelected = callBackSelected;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(ArrayList<VideoModel> lstVideo) {
        this.lstVideoOld = lstVideo;
        this.lstVideo = new ArrayList<>(lstVideo);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VideoHolder(LayoutInflater.from(activity).inflate(R.layout.item_video, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VideoHolder holder, int position) {
        VideoModel video = lstVideo.get(position);

        if (video == null) {
            return;
        }

        SimpleDateFormat format = new SimpleDateFormat("mm:ss", Locale.getDefault());

        Glide.with(activity)
                .load(Uri.parse(video.getUri()))
                .placeholder(R.drawable.ic_err_pic)
                .skipMemoryCache(false)
                .into(holder.ivVid);

        holder.tvName.setText(video.getName());
        if (video.getDuration() != null) {
            holder.tvDuration.setText(format.format(Long.parseLong(video.getDuration())));
        }

        holder.onBind(video);
    }

    @Override
    public int getItemCount() {
        if (!lstVideo.isEmpty()) {
            return lstVideo.size();
        }
        return 0;
    }

    public class VideoHolder extends RecyclerView.ViewHolder {

        private ImageView ivVid;
        private TextView tvDuration, tvName;

        public VideoHolder(@NonNull View itemView) {
            super(itemView);

            ivVid = itemView.findViewById(R.id.ivVid);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvName = itemView.findViewById(R.id.tvVidName);
        }

        public void onBind(VideoModel video) {
            ivVid.setOnClickListener(v -> {
                DataLocalManager.setOption(video.getUri(), "uriVideo");
                DataLocalManager.setOption(video.getRatio(), "ratioVideo");
                DataLocalManager.setCheck("videoService", true);

                if (!Utils.isMyServiceRunning(MyWallpaperService.class, activity)) {
                    Intent mIntent = new Intent();
                    mIntent.setAction(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
                    mIntent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(activity, MyWallpaperService.class));
                    activity.startActivity(mIntent);
                }
                Toast.makeText(activity, "Da click!", Toast.LENGTH_SHORT).show();
            });
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String text) {
        lstVideo.clear();
        if (text == null || text.isEmpty()) {
            lstVideo.addAll(lstVideoOld);
        } else {
            for (VideoModel videoModel : lstVideoOld) {
                if (videoModel.getName().toLowerCase().contains(text.toLowerCase())) {
                    lstVideo.add(videoModel);
                }
            }
        }
        notifyDataSetChanged();
    }
}
