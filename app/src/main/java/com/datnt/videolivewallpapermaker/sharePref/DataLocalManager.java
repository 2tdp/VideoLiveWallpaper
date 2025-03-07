package com.datnt.videolivewallpapermaker.sharePref;

import android.content.Context;

import com.datnt.videolivewallpapermaker.model.BucketPictureModel;
import com.datnt.videolivewallpapermaker.model.BucketVideoModel;
import com.datnt.videolivewallpapermaker.model.PicModel;
import com.datnt.videolivewallpapermaker.model.VideoModel;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class DataLocalManager {

    private static DataLocalManager instance;
    private MySharedPreferences mySharedPreferences;

    public static void init(Context context) {
        instance = new DataLocalManager();
        instance.mySharedPreferences = new MySharedPreferences(context);
    }

    public static DataLocalManager getInstance() {

        if (instance == null) {
            instance = new DataLocalManager();
        }
        return instance;
    }

    public static void setFirstInstall(String key, boolean isFirst) {
        DataLocalManager.getInstance().mySharedPreferences.putBooleanValue(key, isFirst);
    }

    public static boolean getFirstInstall(String key) {
        return DataLocalManager.getInstance().mySharedPreferences.getBooleanValue(key);
    }

    public static void setCheck(String key, boolean volumeOn) {
        DataLocalManager.getInstance().mySharedPreferences.putBooleanValue(key, volumeOn);
    }

    public static boolean getCheck(String key) {
        return DataLocalManager.getInstance().mySharedPreferences.getBooleanValue(key);
    }

    public static void setOption(String option, String key) {
        DataLocalManager.getInstance().mySharedPreferences.putStringwithKey(key, option);
    }

    public static String getOption(String key) {
        return DataLocalManager.getInstance().mySharedPreferences.getStringwithKey(key, "");
    }

    public static void setListPic(ArrayList<PicModel> lstPic, String key) {
        Gson gson = new Gson();
        JsonArray jsonArray = gson.toJsonTree(lstPic).getAsJsonArray();
        String json = jsonArray.toString();

        DataLocalManager.getInstance().mySharedPreferences.putStringwithKey(key, json);
    }

    public static ArrayList<PicModel> getListPic(String key) {
        Gson gson = new Gson();
        JSONObject jsonObject;
        ArrayList<PicModel> lstPic = new ArrayList<>();

        String strJson = DataLocalManager.getInstance().mySharedPreferences.getStringwithKey(key, "");
        try {
            JSONArray jsonArray = new JSONArray(strJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                jsonObject = jsonArray.getJSONObject(i);
                lstPic.add(gson.fromJson(jsonObject.toString(), PicModel.class));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return lstPic;
    }

    public static void setListVid(ArrayList<VideoModel> lstVid, String key) {
        Gson gson = new Gson();
        JsonArray jsonArray = gson.toJsonTree(lstVid).getAsJsonArray();
        String json = jsonArray.toString();

        DataLocalManager.getInstance().mySharedPreferences.putStringwithKey(key, json);
    }

    public static ArrayList<VideoModel> getListVid(String key) {
        Gson gson = new Gson();
        JSONObject jsonObject;
        ArrayList<VideoModel> lstVid = new ArrayList<>();

        String strJson = DataLocalManager.getInstance().mySharedPreferences.getStringwithKey(key, "");
        try {
            JSONArray jsonArray = new JSONArray(strJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                jsonObject = jsonArray.getJSONObject(i);
                lstVid.add(gson.fromJson(jsonObject.toString(), VideoModel.class));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return lstVid;
    }
}
