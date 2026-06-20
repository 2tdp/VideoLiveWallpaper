package com.datnt.videolivewallpapermaker.sharePref

import android.content.Context
import com.datnt.videolivewallpapermaker.model.PicModel
import com.datnt.videolivewallpapermaker.model.VideoModel
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONException
import java.util.ArrayList

class DataLocalManager {

    private var mySharedPreferences: MySharedPreferences? = null

    companion object {
        private var instance: DataLocalManager? = null

        @JvmStatic
        fun init(context: Context) {
            instance = DataLocalManager().apply {
                mySharedPreferences = MySharedPreferences(context)
            }
        }

        @JvmStatic
        fun getInstance(): DataLocalManager {
            if (instance == null) {
                instance = DataLocalManager()
            }
            return instance!!
        }

        @JvmStatic
        fun setFirstInstall(key: String, isFirst: Boolean) {
            getInstance().mySharedPreferences?.putBooleanValue(key, isFirst)
        }

        @JvmStatic
        fun getFirstInstall(key: String): Boolean {
            return getInstance().mySharedPreferences?.getBooleanValue(key) ?: false
        }

        @JvmStatic
        fun setCheck(key: String, volumeOn: Boolean) {
            getInstance().mySharedPreferences?.putBooleanValue(key, volumeOn)
        }

        @JvmStatic
        fun getCheck(key: String): Boolean {
            return getInstance().mySharedPreferences?.getBooleanValue(key) ?: false
        }

        @JvmStatic
        fun setOption(option: String, key: String) {
            getInstance().mySharedPreferences?.putStringwithKey(key, option)
        }

        @JvmStatic
        fun getOption(key: String): String {
            return getInstance().mySharedPreferences?.getStringwithKey(key, "") ?: ""
        }

        @JvmStatic
        fun setListPic(lstPic: ArrayList<PicModel>, key: String) {
            val gson = Gson()
            val jsonArray = gson.toJsonTree(lstPic).asJsonArray
            val json = jsonArray.toString()
            getInstance().mySharedPreferences?.putStringwithKey(key, json)
        }

        @JvmStatic
        fun getListPic(key: String): ArrayList<PicModel> {
            val gson = Gson()
            val lstPic = ArrayList<PicModel>()
            val strJson = getInstance().mySharedPreferences?.getStringwithKey(key, "") ?: ""
            if (strJson.isNotEmpty()) {
                try {
                    val jsonArray = JSONArray(strJson)
                    for (i in 0 until jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)
                        gson.fromJson(jsonObject.toString(), PicModel::class.java)?.let {
                            lstPic.add(it)
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
            return lstPic
        }

        @JvmStatic
        fun setListVid(lstVid: ArrayList<VideoModel>, key: String) {
            val gson = Gson()
            val jsonArray = gson.toJsonTree(lstVid).asJsonArray
            val json = jsonArray.toString()
            getInstance().mySharedPreferences?.putStringwithKey(key, json)
        }

        @JvmStatic
        fun getListVid(key: String): ArrayList<VideoModel> {
            val gson = Gson()
            val lstVid = ArrayList<VideoModel>()
            val strJson = getInstance().mySharedPreferences?.getStringwithKey(key, "") ?: ""
            if (strJson.isNotEmpty()) {
                try {
                    val jsonArray = JSONArray(strJson)
                    for (i in 0 until jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)
                        gson.fromJson(jsonObject.toString(), VideoModel::class.java)?.let {
                            lstVid.add(it)
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
            return lstVid
        }

        @JvmStatic
        fun setLanguage(key: String, language: com.datnt.videolivewallpapermaker.model.LanguageModel?) {
            val gson = Gson()
            val json = gson.toJson(language)
            getInstance().mySharedPreferences?.putStringwithKey(key, json)
        }

        @JvmStatic
        fun getLanguage(key: String): com.datnt.videolivewallpapermaker.model.LanguageModel? {
            val strJson = getInstance().mySharedPreferences?.getStringwithKey(key, "") ?: ""
            if (strJson.isNotEmpty()) {
                val gson = Gson()
                return gson.fromJson(strJson, com.datnt.videolivewallpapermaker.model.LanguageModel::class.java)
            }
            return null
        }

        @JvmStatic
        fun setBoolean(key: String, value: Boolean) {
            getInstance().mySharedPreferences?.putBooleanValue(key, value)
        }

        @JvmStatic
        fun getBoolean(key: String, defaultValue: Boolean): Boolean {
            return getInstance().mySharedPreferences?.getBooleanValue(key) ?: defaultValue
        }
    }
}
