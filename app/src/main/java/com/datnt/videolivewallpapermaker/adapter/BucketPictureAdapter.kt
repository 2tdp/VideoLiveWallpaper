package com.datnt.videolivewallpapermaker.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.DetailsBucketPictureActivity
import com.datnt.videolivewallpapermaker.model.BucketPictureModel
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.util.ArrayList
import androidx.core.net.toUri
import com.datnt.videolivewallpapermaker.callback.ICallBackItem
import com.datnt.videolivewallpapermaker.databinding.ItemBucketBinding
import com.datnt.videolivewallpapermaker.extensions.setOnUnDoubleClickListener
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class BucketPictureAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<BucketPictureAdapter.BucketHolder>() {

    private var lstBucket = mutableListOf<BucketPictureModel>()
    private var lstBucketOld = mutableListOf<BucketPictureModel>()

    var callBack: ICallBackItem? = null
    private val index = 0

    @SuppressLint("NotifyDataSetChanged")
    fun setData(lstBucket: ArrayList<BucketPictureModel>) {
        this.lstBucketOld = lstBucket
        this.lstBucket = ArrayList(lstBucket)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BucketHolder {
        return BucketHolder(ItemBucketBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = if (lstBucket.isNotEmpty()) lstBucket.size else 0

    override fun onBindViewHolder(holder: BucketHolder, position: Int) {
        holder.onBind(position)
    }

    inner class BucketHolder(private val binding: ItemBucketBinding) : RecyclerView.ViewHolder(binding.root) {

        fun onBind(pos: Int) {
            val bucket = lstBucket[pos]

            Glide.with(context)
                .load(bucket.lstPic[index].uri?.toUri() ?: "")
                .placeholder(R.drawable.ic_err_pic)
                .skipMemoryCache(false)
                .into(binding.ivBucket)

            binding.tvBucket.text = bucket.bucket
            binding.tvQuantity.text = bucket.lstPic.size.toString()

            binding.ivBucket.setOnUnDoubleClickListener {
                callBack?.callBack(bucket, pos)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun filter(text: String?) {
        lstBucket.clear()
        if (text.isNullOrEmpty()) {
            lstBucket.addAll(lstBucketOld)
        } else {
            for (bucketPictureModel in lstBucketOld) {
                if (bucketPictureModel.bucket?.lowercase()?.contains(text.lowercase()) == true) {
                    lstBucket.add(bucketPictureModel)
                }
            }
        }
        notifyDataSetChanged()
    }
}
