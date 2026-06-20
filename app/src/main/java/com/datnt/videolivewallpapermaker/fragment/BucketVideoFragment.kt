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
import com.datnt.videolivewallpapermaker.activity.DetailsBucketVideoActivity
import com.datnt.videolivewallpapermaker.activity.base.BaseFragment
import com.datnt.videolivewallpapermaker.adapter.BucketVideoAdapter
import com.datnt.videolivewallpapermaker.callback.ICallBackItem
import com.datnt.videolivewallpapermaker.databinding.BucketVideoFragmentBinding
import com.datnt.videolivewallpapermaker.model.BucketVideoModel
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject

@AndroidEntryPoint
class BucketVideoFragment : BaseFragment<BucketVideoFragmentBinding>(BucketVideoFragmentBinding::inflate) {

    companion object {
        fun newInstance(): BucketVideoFragment {
            val args = Bundle()

            val fragment = BucketVideoFragment()
            fragment.arguments = args
            return fragment
        }
    }

    @Inject lateinit var bucketVideoAdapter: BucketVideoAdapter

    override fun setUp() {
        showLoading(false)

        bucketVideoAdapter.callBack = object : ICallBackItem {
            override fun callBack(ob: Any?, position: Int) {
                if (ob is BucketVideoModel) {
                    val intent = Intent(activity, DetailsBucketVideoActivity::class.java)
                    intent.putExtra("bucket", ob.bucket)
                    startIntent(intent, false)

                    DataLocalManager.setListVid(ob.lstVid, "lstVid")
                }
            }
        }

        binding.ivExitSearch.setOnClickListener { binding.etSearch.setText("") }

        if (Data.getBucketVideoList().isEmpty()) {
            binding.rcvVideo.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
        }

        filterSongs()

        lifecycleScope.launch(Dispatchers.Main) {
            sortList(Data.getBucketVideoList())
        }
    }

    fun sortList(lstBucket: ArrayList<BucketVideoModel>) {
        bucketVideoAdapter.setData(lstBucket)
        binding.rcvVideo.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = bucketVideoAdapter
        }

        hideLoading()
    }

    private fun filterSongs() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
                if (charSequence.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                bucketVideoAdapter.filter(charSequence?.toString())
            }

            override fun afterTextChanged(editable: Editable?) {
                if (editable.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                bucketVideoAdapter.filter(editable?.toString())
            }
        })
    }
}
