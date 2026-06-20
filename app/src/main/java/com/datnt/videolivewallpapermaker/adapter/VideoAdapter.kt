package com.datnt.videolivewallpapermaker.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.ultis.Utils
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected
import com.datnt.videolivewallpapermaker.model.VideoModel
import com.datnt.videolivewallpapermaker.service.MyWallpaperService
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Locale

class VideoAdapter(
    private val activity: Activity,
    private val callBackSelected: ICallBackSelected
) : RecyclerView.Adapter<VideoAdapter.VideoHolder>() {

    private var lstVideo: ArrayList<VideoModel> = ArrayList()
    private var lstVideoOld: ArrayList<VideoModel> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setData(lstVideo: ArrayList<VideoModel>) {
        this.lstVideoOld = lstVideo
        this.lstVideo = ArrayList(lstVideo)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoHolder {
        return VideoHolder(
            LayoutInflater.from(activity).inflate(R.layout.item_video, parent, false)
        )
    }

    override fun onBindViewHolder(holder: VideoHolder, position: Int) {
        val video = lstVideo[position] ?: return

        val format = SimpleDateFormat("mm:ss", Locale.getDefault())

        Glide.with(activity)
            .load(Uri.parse(video.uri))
            .placeholder(R.drawable.ic_err_pic)
            .skipMemoryCache(false)
            .into(holder.ivVid)

        holder.tvName.text = video.name
        video.duration?.let {
            try {
                holder.tvDuration.text = format.format(it.toLong())
            } catch (e: NumberFormatException) {
                holder.tvDuration.text = it
            }
        }

        holder.onBind(video)
    }

    override fun getItemCount(): Int {
        return if (lstVideo.isNotEmpty()) lstVideo.size else 0
    }

    inner class VideoHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivVid: ImageView = itemView.findViewById(R.id.ivVid)
        val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        val tvName: TextView = itemView.findViewById(R.id.tvVidName)

        fun onBind(video: VideoModel) {
            ivVid.setOnClickListener {
                DataLocalManager.setOption(video.uri ?: "", "uriVideo")
                DataLocalManager.setOption(video.ratio ?: "", "ratioVideo")
                DataLocalManager.setCheck("videoService", true)

                if (!Utils.isMyServiceRunning(MyWallpaperService::class.java, activity)) {
                    val mIntent = Intent().apply {
                        action = WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
                        putExtra(
                            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                            ComponentName(activity, MyWallpaperService::class.java)
                        )
                    }
                    activity.startActivity(mIntent)
                }
                Toast.makeText(activity, "Da click!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun filter(text: String?) {
        lstVideo.clear()
        if (text.isNullOrEmpty()) {
            lstVideo.addAll(lstVideoOld)
        } else {
            for (videoModel in lstVideoOld) {
                if (videoModel.name?.lowercase()?.contains(text.lowercase()) == true) {
                    lstVideo.add(videoModel)
                }
            }
        }
        notifyDataSetChanged()
    }
}
