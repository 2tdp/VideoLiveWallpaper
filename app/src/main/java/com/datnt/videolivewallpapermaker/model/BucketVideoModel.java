package com.datnt.videolivewallpapermaker.model;

import java.io.Serializable;
import java.util.ArrayList;

public class BucketVideoModel implements Serializable {

    private ArrayList<VideoModel> lstVid;
    private String bucket;

    public BucketVideoModel(ArrayList<VideoModel> lstVid, String bucket) {
        this.lstVid = lstVid;
        this.bucket = bucket;
    }

    public ArrayList<VideoModel> getLstVid() {
        return lstVid;
    }

    public void setLstVid(ArrayList<VideoModel> lstVid) {
        this.lstVid = lstVid;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }
}
