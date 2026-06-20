package com.datnt.videolivewallpapermaker

import androidx.core.content.ContextCompat
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.adapter.ViewPagerAddFragmentsAdapter
import com.datnt.videolivewallpapermaker.databinding.ActivityMainBinding
import com.datnt.videolivewallpapermaker.extensions.setOnUnDoubleClickListener
import com.datnt.videolivewallpapermaker.fragment.BucketPictureFragment
import com.datnt.videolivewallpapermaker.fragment.BucketVideoFragment
import com.datnt.videolivewallpapermaker.ultis.DepthPageTransformer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    private val picFragment: BucketPictureFragment by lazy { BucketPictureFragment.newInstance() }
    private val videFragment: BucketVideoFragment by lazy { BucketVideoFragment.newInstance() }

    override fun setUp() {
        binding.viewPager.apply {
            adapter = ViewPagerAddFragmentsAdapter(supportFragmentManager, lifecycle).apply {
                addFrag(picFragment)
                addFrag(videFragment)
            }
            offscreenPageLimit = 2
            setPageTransformer(DepthPageTransformer())
        }

        binding.tvPic.setOnUnDoubleClickListener {
            if (binding.viewPager.currentItem != 0) actionTab(0)
        }
        binding.tvVid.setOnUnDoubleClickListener {
            if (binding.viewPager.currentItem != 1) actionTab(1)
        }
    }

    private fun actionTab(pos: Int) {
        binding.viewPager.setCurrentItem(pos, true)

        binding.tvPic.setBackgroundResource(R.drawable.bg_button_disable)
        binding.tvPic.setTextColor(ContextCompat.getColor(this, R.color.black))

        binding.tvVid.setBackgroundResource(R.drawable.bg_button_disable)
        binding.tvVid.setTextColor(ContextCompat.getColor(this, R.color.black))

        when(pos) {
            0 -> {
                binding.tvPic.setBackgroundResource(R.drawable.bg_button_enable)
                binding.tvPic.setTextColor(ContextCompat.getColor(this, R.color.white))
            }
            1 -> {
                binding.tvVid.setBackgroundResource(R.drawable.bg_button_enable)
                binding.tvVid.setTextColor(ContextCompat.getColor(this, R.color.white))
            }
        }
    }
}
