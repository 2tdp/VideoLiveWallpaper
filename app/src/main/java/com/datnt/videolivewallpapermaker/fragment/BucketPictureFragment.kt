package com.datnt.videolivewallpapermaker.fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.datnt.videolivewallpapermaker.Data
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.DetailsBucketPictureActivity
import com.datnt.videolivewallpapermaker.activity.base.BaseFragment
import com.datnt.videolivewallpapermaker.adapter.BucketPictureAdapter
import com.datnt.videolivewallpapermaker.callback.ICallBackItem
import com.datnt.videolivewallpapermaker.databinding.BucketPictureFragmentBinding
import com.datnt.videolivewallpapermaker.model.BucketPictureModel
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject

@AndroidEntryPoint
class BucketPictureFragment : BaseFragment<BucketPictureFragmentBinding>(BucketPictureFragmentBinding::inflate) {

    companion object {
        fun newInstance(): BucketPictureFragment {
            val args = Bundle()

            val fragment = BucketPictureFragment()
            fragment.arguments = args
            return fragment
        }
    }

    @Inject lateinit var bucketPictureAdapter: BucketPictureAdapter

    override fun setUp() {
        showLoading(false)

        bucketPictureAdapter.callBack = object : ICallBackItem {
            override fun callBack(ob: Any?, position: Int) {
                if (ob is BucketPictureModel) {
                    val intent = Intent(context, DetailsBucketPictureActivity::class.java)
                    intent.putExtra("bucket", ob.bucket)
                    startIntent(intent, false)

                    DataLocalManager.setListPic(ob.lstPic, "lstPic")
                }
            }
        }
        binding.ivExitSearch.setOnClickListener { binding.etSearch.setText("") }

        if (Data.getBucketPictureList().isEmpty()) {
            binding.rcvBucket.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
        }

        filterBucket()

        lifecycleScope.launch(Dispatchers.Main) {
            sortList(Data.getBucketPictureList())
        }
    }

    fun sortList(lstBucket: ArrayList<BucketPictureModel>) {
        bucketPictureAdapter.setData(lstBucket)
        binding.rcvBucket.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = bucketPictureAdapter
        }

        hideLoading()
    }

    private fun filterBucket() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
                if (charSequence.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                bucketPictureAdapter?.filter(charSequence?.toString())
            }

            override fun afterTextChanged(editable: Editable?) {
                if (editable.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                bucketPictureAdapter?.filter(editable?.toString())
            }
        })
    }
}
