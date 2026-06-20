package com.datnt.videolivewallpapermaker.activity

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.adapter.VideoAdapter
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected
import com.datnt.videolivewallpapermaker.databinding.ActivityDetailsBucketVideoBinding
import com.datnt.videolivewallpapermaker.model.VideoModel
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.util.Collections
import java.util.Timer
import java.util.TimerTask

class DetailsBucketVideoActivity : BaseActivity<ActivityDetailsBucketVideoBinding>(ActivityDetailsBucketVideoBinding::inflate) {

    private var videoAdapter: VideoAdapter? = null
    private var manager: GridLayoutManager? = null

    override fun setUp() {
        init()
    }

    private fun init() {
        binding.ivMore.setOnClickListener { clickMore() }
        binding.ivExitSearch.setOnClickListener { binding.etSearch.setText("") }
        binding.ivBack.setOnClickListener { onBackPressed() }
        binding.tvBucket.text = intent.getStringExtra("bucket")

        filterPic()

        videoAdapter = VideoAdapter(this, object : ICallBackSelected {
            override fun selected(selected: Int) {}
            override fun onLongClick(click: Boolean, position: Int) {}
        })
        sortListVid()
    }

    private fun clickMore() {
        val context = ContextThemeWrapper(this, R.style.myPopup)
        val popupMenu = android.widget.PopupMenu(context, binding.ivMore, GravityCompat.START)
        popupMenu.menuInflater.inflate(R.menu.menu_more_vid, popupMenu.menu)
        popupMenu.show()

        popupMenu.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.itSort) {
                clickSort()
                true
            } else {
                false
            }
        }
    }

    fun sortList(lstVid: ArrayList<VideoModel>) {
        videoAdapter?.setData(lstVid)
        manager = GridLayoutManager(this, 2)
        binding.rcvVideo.layoutManager = manager
        binding.rcvVideo.adapter = videoAdapter
    }

    private fun clickSort() {
        val timer = Timer()

        val v = LayoutInflater.from(this).inflate(R.layout.dialog_sort_video, null)
        val rgSort = v.findViewById<RadioGroup>(R.id.rgSort)
        val rbDefault = v.findViewById<RadioButton>(R.id.rbDefault)
        val rbDuration = v.findViewById<RadioButton>(R.id.rbDuration)
        val rbName = v.findViewById<RadioButton>(R.id.rbName)
        val rbSize = v.findViewById<RadioButton>(R.id.rbSize)

        val dialog = AlertDialog.Builder(this, R.style.SheetDialog).create().apply {
            setView(v)
            show()
        }

        when (DataLocalManager.getOption("sort")) {
            "default" -> rbDefault.isChecked = true
            "duration" -> rbDuration.isChecked = true
            "name" -> rbName.isChecked = true
            "size" -> rbSize.isChecked = true
        }

        rgSort.setOnCheckedChangeListener { _, id ->
            if (id == R.id.rbDuration) {
                DataLocalManager.setOption("duration", "sort")
            } else if (id == R.id.rbName) {
                DataLocalManager.setOption("name", "sort")
            } else if (id == R.id.rbSize) {
                DataLocalManager.setOption("size", "sort")
            } else {
                DataLocalManager.setOption("default", "sort")
            }
            sortListVid()

            timer.schedule(object : TimerTask() {
                override fun run() {
                    dialog.cancel()
                }
            }, 100)
        }
    }

    private fun sortListVid() {
        val lstPic = DataLocalManager.getListVid("lstVid")

        when (DataLocalManager.getOption("sort")) {
            "default" -> sortList(lstPic)
            "duration" -> {
                Collections.sort(lstPic) { s1, s2 -> (s1.duration ?: "").compareTo(s2.duration ?: "") }
                sortList(lstPic)
            }
            "name" -> {
                Collections.sort(lstPic) { s1, s2 -> (s1.name ?: "").compareTo(s2.name ?: "") }
                sortList(lstPic)
            }
            "size" -> {
                Collections.sort(lstPic) { s1, s2 -> (s1.size ?: "").compareTo(s2.size ?: "") }
                sortList(lstPic)
            }
        }
    }

    private fun filterPic() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {}

            override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
                if (charSequence.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                videoAdapter?.filter(charSequence?.toString())
            }

            override fun afterTextChanged(editable: Editable?) {
                if (editable.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                videoAdapter?.filter(editable?.toString())
            }
        })
    }
}
