package com.datnt.videolivewallpapermaker.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.service.wallpaper.WallpaperService;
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
import com.datnt.videolivewallpapermaker.model.PicModel;
import com.datnt.videolivewallpapermaker.service.MyPictureWallpaperService;
import com.datnt.videolivewallpapermaker.service.MyWallpaperService;
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager;

import java.util.ArrayList;

public class PictureAdapter extends RecyclerView.Adapter<PictureAdapter.VideoHolder> {

    private final Activity activity;
    private final ICallBackSelected callBackSelected;
    private ArrayList<PicModel> lstPic, lstPicOld;

    private boolean check;

    public PictureAdapter(Activity activity, ICallBackSelected callBackSelected) {
        this.activity = activity;
        this.callBackSelected = callBackSelected;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(ArrayList<PicModel> lstPic) {
        this.lstPicOld = lstPic;
        this.lstPic = new ArrayList<>(lstPic);
        notifyData();
    }

    @NonNull
    @Override
    public VideoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VideoHolder(LayoutInflater.from(activity).inflate(R.layout.item_picture, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VideoHolder holder, int position) {
        PicModel picture = lstPic.get(position);

        if (picture == null) {
            return;
        }

        if (check) {
            holder.ivSelected.setVisibility(View.VISIBLE);
            if (picture.isCheck()) {
                holder.ivSelected.setImageResource(R.drawable.ic_selected);
            } else {
                holder.ivSelected.setImageResource(R.drawable.ic_unselected);
            }
        } else {
            holder.ivSelected.setVisibility(View.GONE);
        }

        Glide.with(activity)
                .load(Uri.parse(picture.getUri()))
                .placeholder(R.drawable.ic_err_pic)
                .skipMemoryCache(false)
                .into(holder.ivPic);

        holder.tvPic.setText(picture.getTitle());

        holder.onBind(position);
    }

    @Override
    public int getItemCount() {
        if (!lstPic.isEmpty()) {
            return lstPic.size();
        }
        return 0;
    }

    public class VideoHolder extends RecyclerView.ViewHolder {

        private final ImageView ivPic;
        private final ImageView ivSelected;
        private final TextView tvPic;

        public VideoHolder(@NonNull View itemView) {
            super(itemView);

            ivPic = itemView.findViewById(R.id.ivPic);
            tvPic = itemView.findViewById(R.id.tvPic);
            ivSelected = itemView.findViewById(R.id.ivSelected);
        }

        @SuppressLint("NotifyDataSetChanged")
        public void onBind(int position) {
            PicModel picture = lstPic.get(position);
            ivPic.setOnClickListener(v -> {
                if (check) {
                    int pos = getBindingAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) {
                        return;
                    }
                    if (!picture.isCheck()) {
                        ivSelected.setImageResource(R.drawable.ic_selected);
                        picture.setCheck(true);
                    } else {
                        ivSelected.setImageResource(R.drawable.ic_unselected);
                        picture.setCheck(false);
                    }
                    setCount();
                } else {
                    // cai nay la click 1 anh
                    ArrayList<PicModel> picModels = new ArrayList<>();
                    picModels.add(picture);
                    DataLocalManager.setListPic(picModels, "lstPicService");
                    DataLocalManager.setCheck("slideByHand", false);
                    DataLocalManager.setCheck("videoService", false);

                    if (!Utils.isMyServiceRunning(MyWallpaperService.class, activity)) {
                        Intent mIntent = new Intent();
                        mIntent.setAction(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
                        mIntent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(activity, MyWallpaperService.class));
                        activity.startActivity(mIntent);
                    }
                    Toast.makeText(activity, "Da click!", Toast.LENGTH_SHORT).show();
                }
            });

            ivPic.setOnLongClickListener(v -> {
                callBackSelected.onLongClick(true, position);
                setCount();
                return true;
            });
        }
    }

    private void setCount() {
        int count = 0;
        for (int i = 0; i < lstPic.size(); i++) {
            if (lstPic.get(i).isCheck()) {
                count++;
            }
        }
        callBackSelected.selected(count);
    }

    public ArrayList<PicModel> getAllPic() {
        return lstPic;
    }

    public ArrayList<PicModel> getSelected() {
        ArrayList<PicModel> lstPicSelected = new ArrayList<>();
        for (int i = 0; i < lstPic.size(); i++) {
            if (lstPic.get(i).isCheck()) {
                lstPicSelected.add(lstPic.get(i));
            }
        }

        return lstPicSelected;
    }

    public void setAllCheck(boolean checkAll, int position) {
        check = position != -1;
        if (checkAll) {
            for (int i = 0; i < lstPic.size(); i++) {
                lstPic.get(i).setCheck(true);
            }
        } else {
            for (int i = 0; i < lstPic.size(); i++) {
                lstPic.get(i).setCheck(i == position);
            }
        }
        notifyData();
    }

    public void filter(String text) {
        lstPic.clear();
        if (text == null || text.isEmpty()) {
            lstPic.addAll(lstPicOld);
        } else {
            for (PicModel picModel : lstPicOld) {
                if (picModel.getTitle().toLowerCase().contains(text.toLowerCase())) {
                    lstPic.add(picModel);
                }
            }
        }
        notifyData();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void notifyData() {
        notifyDataSetChanged();
    }
}
