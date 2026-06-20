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
import com.datnt.videolivewallpapermaker.model.PicModel
import com.datnt.videolivewallpapermaker.service.MyWallpaperService
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.util.ArrayList

class PictureAdapter(
    private val activity: Activity,
    private val callBackSelected: ICallBackSelected
) : RecyclerView.Adapter<PictureAdapter.VideoHolder>() {

    private var lstPic: ArrayList<PicModel> = ArrayList()
    private var lstPicOld: ArrayList<PicModel> = ArrayList()
    private var check = false

    @SuppressLint("NotifyDataSetChanged")
    fun setData(lstPic: ArrayList<PicModel>) {
        this.lstPicOld = lstPic
        this.lstPic = ArrayList(lstPic)
        notifyData()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoHolder {
        return VideoHolder(
            LayoutInflater.from(activity).inflate(R.layout.item_picture, parent, false)
        )
    }

    override fun onBindViewHolder(holder: VideoHolder, position: Int) {
        val picture = lstPic[position] ?: return

        if (check) {
            holder.ivSelected.visibility = View.VISIBLE
            if (picture.isCheck) {
                holder.ivSelected.setImageResource(R.drawable.ic_selected)
            } else {
                holder.ivSelected.setImageResource(R.drawable.ic_unselected)
            }
        } else {
            holder.ivSelected.visibility = View.GONE
        }

        Glide.with(activity)
            .load(Uri.parse(picture.uri))
            .placeholder(R.drawable.ic_err_pic)
            .skipMemoryCache(false)
            .into(holder.ivPic)

        holder.tvPic.text = picture.title

        holder.onBind(position)
    }

    override fun getItemCount(): Int {
        return if (lstPic.isNotEmpty()) lstPic.size else 0
    }

    inner class VideoHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPic: ImageView = itemView.findViewById(R.id.ivPic)
        val ivSelected: ImageView = itemView.findViewById(R.id.ivSelected)
        val tvPic: TextView = itemView.findViewById(R.id.tvPic)

        @SuppressLint("NotifyDataSetChanged")
        fun onBind(position: Int) {
            val picture = lstPic[position]
            ivPic.setOnClickListener {
                if (check) {
                    val pos = bindingAdapterPosition
                    if (pos == RecyclerView.NO_POSITION) {
                        return@setOnClickListener
                    }
                    if (!picture.isCheck) {
                        ivSelected.setImageResource(R.drawable.ic_selected)
                        picture.isCheck = true
                    } else {
                        ivSelected.setImageResource(R.drawable.ic_unselected)
                        picture.isCheck = false
                    }
                    setCount()
                } else {
                    val picModels = ArrayList<PicModel>()
                    picModels.add(picture)
                    DataLocalManager.setListPic(picModels, "lstPicService")
                    DataLocalManager.setCheck("slideByHand", false)
                    DataLocalManager.setCheck("videoService", false)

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

            ivPic.setOnLongClickListener {
                callBackSelected.onLongClick(true, position)
                setCount()
                true
            }
        }
    }

    private fun setCount() {
        var count = 0
        for (i in lstPic.indices) {
            if (lstPic[i].isCheck) {
                count++
            }
        }
        callBackSelected.selected(count)
    }

    fun getAllPic(): ArrayList<PicModel> {
        return lstPic
    }

    fun getSelected(): ArrayList<PicModel> {
        val lstPicSelected = ArrayList<PicModel>()
        for (i in lstPic.indices) {
            if (lstPic[i].isCheck) {
                lstPicSelected.add(lstPic[i])
            }
        }
        return lstPicSelected
    }

    fun setAllCheck(checkAll: Boolean, position: Int) {
        check = position != -1
        if (checkAll) {
            for (i in lstPic.indices) {
                lstPic[i].isCheck = true
            }
        } else {
            for (i in lstPic.indices) {
                lstPic[i].isCheck = (i == position)
            }
        }
        notifyData()
    }

    fun filter(text: String?) {
        lstPic.clear()
        if (text.isNullOrEmpty()) {
            lstPic.addAll(lstPicOld)
        } else {
            for (picModel in lstPicOld) {
                if (picModel.title?.lowercase()?.contains(text.lowercase()) == true) {
                    lstPic.add(picModel)
                }
            }
        }
        notifyData()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun notifyData() {
        notifyDataSetChanged()
    }
}
