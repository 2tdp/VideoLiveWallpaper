package com.datnt.videolivewallpapermaker.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.callback.ICallBackItem
import com.datnt.videolivewallpapermaker.databinding.ItemBucketBinding
import com.datnt.videolivewallpapermaker.model.BucketVideoModel
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class BucketVideoAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<BucketVideoAdapter.BucketHolder>() {

    private var lstBucket = mutableListOf<BucketVideoModel>()
    private var lstBucketOld = mutableListOf<BucketVideoModel>()
    var callBack: ICallBackItem? = null
    private val index = 0

    @SuppressLint("NotifyDataSetChanged")
    fun setData(lstBucket: ArrayList<BucketVideoModel>) {
        this.lstBucketOld = lstBucket
        this.lstBucket = ArrayList(lstBucket)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BucketHolder {
        return BucketHolder(ItemBucketBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = if (lstBucket.isNotEmpty()) lstBucket.size else 0

    override fun onBindViewHolder(holder: BucketHolder, position: Int) {
        holder.onBind(position)
    }

    inner class BucketHolder(private val binding: ItemBucketBinding) : RecyclerView.ViewHolder(binding.root) {

        fun onBind(position: Int) {
            val bucket = lstBucket[position]

            Glide.with(context)
                .load(bucket.lstVid[index].uri?.toUri())
                .placeholder(R.drawable.ic_err_pic)
                .skipMemoryCache(false)
                .into(binding.ivBucket)

            binding.tvBucket.text = bucket.bucket
            binding.tvQuantity.text = bucket.lstVid.size.toString()

            binding.ivBucket.setOnClickListener {
                callBack?.callBack(bucket, position)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun filter(text: String?) {
        lstBucket.clear()
        if (text.isNullOrEmpty()) {
            lstBucket.addAll(lstBucketOld)
        } else {
            for (bucketVideoModel in lstBucketOld) {
                if (bucketVideoModel.bucket?.lowercase()?.contains(text.lowercase()) == true) {
                    lstBucket.add(bucketVideoModel)
                }
            }
        }
        notifyDataSetChanged()
    }
}
