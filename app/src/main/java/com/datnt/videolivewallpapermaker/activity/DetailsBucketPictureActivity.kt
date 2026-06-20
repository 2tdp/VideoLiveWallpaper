package com.datnt.videolivewallpapermaker.activity

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.datnt.videolivewallpapermaker.R
import com.datnt.videolivewallpapermaker.ultis.Utils
import com.datnt.videolivewallpapermaker.activity.base.BaseActivity
import com.datnt.videolivewallpapermaker.adapter.PictureAdapter
import com.datnt.videolivewallpapermaker.callback.ICallBackSelected
import com.datnt.videolivewallpapermaker.databinding.ActivityDetailsBucketPictureBinding
import com.datnt.videolivewallpapermaker.model.PicModel
import com.datnt.videolivewallpapermaker.service.MyPictureWallpaperService
import com.datnt.videolivewallpapermaker.sharePref.DataLocalManager
import java.util.ArrayList
import java.util.Collections
import java.util.Timer
import java.util.TimerTask

class DetailsBucketPictureActivity : BaseActivity<ActivityDetailsBucketPictureBinding>(ActivityDetailsBucketPictureBinding::inflate) {

    private var pictureAdapter: PictureAdapter? = null
    private var manager: GridLayoutManager? = null

    override fun setUp() {
        init()
    }

    private fun init() {
        binding.cbAll.setOnClickListener { clickAll() }
        binding.tvAllow.setOnClickListener { clickSetWallPager() }
        binding.tvCancel.setOnClickListener { cancelSlide() }
        binding.ivMore.setOnClickListener { clickMore() }
        binding.ivExitSearch.setOnClickListener { binding.etSearch.setText("") }
        binding.ivBack.setOnClickListener { onBackPressed() }
        binding.tvBucket.text = intent.getStringExtra("bucket")

        filterPic()

        pictureAdapter = PictureAdapter(this, object : ICallBackSelected {
            override fun selected(selected: Int) {
                binding.cbAll.isChecked = (selected == pictureAdapter?.getAllPic()?.size)
                binding.tvSelected.text = selected.toString()
            }

            override fun onLongClick(click: Boolean, position: Int) {
                pictureAdapter?.setAllCheck(false, position)
                clickSlide()
            }
        })
        sortListPic()
    }

    private fun clickAll() {
        pictureAdapter?.let { adapter ->
            if (binding.cbAll.isChecked) {
                adapter.setAllCheck(true, -2)
                binding.tvSelected.text = adapter.getAllPic().size.toString()
            } else {
                binding.cbAll.isChecked = false
                adapter.setAllCheck(false, -2)
                binding.tvSelected.text = "0"
            }
        }
    }

    private fun clickSetWallPager() {
        DataLocalManager.setCheck("slideShow", true)
        DataLocalManager.setCheck("videoService", false)
        pictureAdapter?.let { adapter ->
            DataLocalManager.setListPic(adapter.getSelected(), "lstPicService")
        }
        if (!Utils.isMyServiceRunning(MyPictureWallpaperService::class.java, this)) {
            val mIntent = Intent().apply {
                action = WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@DetailsBucketPictureActivity, MyPictureWallpaperService::class.java)
                )
            }
            startActivity(mIntent)
        }
        Toast.makeText(this, "Da click!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun clickMore() {
        val context = ContextThemeWrapper(this, R.style.myPopup)
        val popupMenu = android.widget.PopupMenu(context, binding.ivMore, GravityCompat.START)
        popupMenu.menuInflater.inflate(R.menu.menu_more_pic, popupMenu.menu)
        popupMenu.show()

        popupMenu.setOnMenuItemClickListener { item ->
            val itemId = item.itemId
            if (itemId == R.id.itSlideShow) {
                clickSlide()
                true
            } else if (itemId == R.id.itSort) {
                clickSort()
                true
            } else {
                false
            }
        }
    }

    private fun clickSlide() {
        binding.ivMore.visibility = View.GONE
        binding.rlSelected.visibility = View.VISIBLE
        binding.llSelectAll.visibility = View.VISIBLE
        pictureAdapter?.notifyData()
    }

    fun sortList(lstPic: ArrayList<PicModel>) {
        pictureAdapter?.setData(lstPic)
        manager = GridLayoutManager(this, 2)
        binding.rcvPic.layoutManager = manager
        binding.rcvPic.adapter = pictureAdapter
    }

    private fun clickSort() {
        val timer = Timer()

        val v = LayoutInflater.from(this).inflate(R.layout.dialog_sort_picture, null)
        val rgSort = v.findViewById<RadioGroup>(R.id.rgSort)
        val rbDefault = v.findViewById<RadioButton>(R.id.rbDefault)
        val rbDate = v.findViewById<RadioButton>(R.id.rbDate)
        val rbName = v.findViewById<RadioButton>(R.id.rbName)
        val rbSize = v.findViewById<RadioButton>(R.id.rbSize)

        val dialog = AlertDialog.Builder(this, R.style.SheetDialog).create().apply {
            setView(v)
            show()
        }

        when (DataLocalManager.getOption("sort")) {
            "default" -> rbDefault.isChecked = true
            "date" -> rbDate.isChecked = true
            "name" -> rbName.isChecked = true
            "size" -> rbSize.isChecked = true
        }

        rgSort.setOnCheckedChangeListener { _, id ->
            if (id == R.id.rbDate) {
                DataLocalManager.setOption("date", "sort")
            } else if (id == R.id.rbName) {
                DataLocalManager.setOption("name", "sort")
            } else if (id == R.id.rbSize) {
                DataLocalManager.setOption("size", "sort")
            } else {
                DataLocalManager.setOption("default", "sort")
            }
            sortListPic()

            timer.schedule(object : TimerTask() {
                override fun run() {
                    dialog.cancel()
                }
            }, 100)
        }
    }

    private fun sortListPic() {
        val lstPic = DataLocalManager.getListPic("lstPic")

        when (DataLocalManager.getOption("sort")) {
            "default" -> sortList(lstPic)
            "date" -> {
                Collections.sort(lstPic) { s1, s2 -> (s1.date_add ?: "").compareTo(s2.date_add ?: "") }
                sortList(lstPic)
            }
            "name" -> {
                Collections.sort(lstPic) { s1, s2 -> (s1.title ?: "").compareTo(s2.title ?: "") }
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
                pictureAdapter?.filter(charSequence?.toString())
            }

            override fun afterTextChanged(editable: Editable?) {
                if (editable.isNullOrEmpty()) {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_search)
                } else {
                    binding.ivExitSearch.setImageResource(R.drawable.ic_exit)
                }
                pictureAdapter?.filter(editable?.toString())
            }
        })
    }

    private fun cancelSlide() {
        binding.tvSelected.text = ""
        binding.cbAll.isChecked = false
        pictureAdapter?.setAllCheck(false, -1)
        binding.rlSelected.visibility = View.GONE
        binding.llSelectAll.visibility = View.GONE
        binding.ivMore.visibility = View.VISIBLE
        pictureAdapter?.notifyData()
    }
}
