package com.datnt.videolivewallpapermaker.model;

import java.io.Serializable;

public class VideoModel implements Serializable {

    private String id;
    private String name;
    private String artist;
    private String duration;
    private String size;
    private String album;
    private String path;
    private String uri;
    private String ratio;
    private boolean isCheck;

    public VideoModel(String id, String name, String artist, String duration, String size, String album, String path, String uri, String ratio, boolean isCheck) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.duration = duration;
        this.size = size;
        this.album = album;
        this.path = path;
        this.uri = uri;
        this.ratio = ratio;
        this.isCheck = isCheck;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getRatio() {
        return ratio;
    }

    public void setRatio(String ratio) {
        this.ratio = ratio;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public void setCheck(boolean check) {
        isCheck = check;
    }
}
