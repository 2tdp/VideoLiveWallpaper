package com.datnt.videolivewallpapermaker;

import android.app.Activity;
import android.content.ContentUris;
import android.database.Cursor;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Log;

import com.datnt.videolivewallpapermaker.model.BucketPictureModel;
import com.datnt.videolivewallpapermaker.model.BucketVideoModel;
import com.datnt.videolivewallpapermaker.model.PicModel;
import com.datnt.videolivewallpapermaker.model.VideoModel;

import java.io.IOException;
import java.util.ArrayList;

public class Data {

    //Video
    private static final String[] EXTERNAL_COLUMNS_VIDEO = new String[]{
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.ARTIST,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.ALBUM,
            MediaStore.Video.Media.DATA,
            "\"" + MediaStore.Video.Media.EXTERNAL_CONTENT_URI + "\""
    };

    private static final String[] EXTERNAL_COLUMNS_VIDEO_API_Q = new String[]{
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.ARTIST,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.ALBUM,
            MediaStore.Video.Media.DATA,
    };

    //Picture
    private static final String[] EXTERNAL_COLUMNS_PIC = new String[]{
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.TITLE,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATA,
            "\"" + MediaStore.Images.Media.EXTERNAL_CONTENT_URI + "\""
    };

    private static final String[] EXTERNAL_COLUMNS_PIC_API_Q = new String[]{
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.TITLE,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATA
    };

    public static ArrayList<BucketVideoModel> getBucketVideoList(Activity activity) {

        ArrayList<BucketVideoModel> lstBucket = new ArrayList<>();
        ArrayList<VideoModel> lstVideo;
        Uri CONTENT_URI;
        String[] COLUMNS;

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            CONTENT_URI = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
            COLUMNS = EXTERNAL_COLUMNS_VIDEO_API_Q;
        } else {
            CONTENT_URI = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            COLUMNS = EXTERNAL_COLUMNS_VIDEO;
        }

        try (Cursor cursor = activity.getContentResolver().query(
                CONTENT_URI,
                COLUMNS,
                null,
                null,
                MediaStore.Video.Media.DEFAULT_SORT_ORDER)) {
            int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
            int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE);
            int bucketColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME);
            int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.ARTIST);
            int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
            int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE);
            int albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.ALBUM);
            int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);

            while (cursor.moveToNext()) {
                String id = cursor.getString(idColumn);
                String title = cursor.getString(titleColumn);
                String bucket = cursor.getString(bucketColumn);
                String artist = cursor.getString(artistColumn);
                String duration = cursor.getString(durationColumn);
                String size = cursor.getString(sizeColumn);
                String album = cursor.getString(albumColumn);
                String data = cursor.getString(dataColumn);

                Uri contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, Long.parseLong(id));

                try {
                    retriever.setDataSource(activity, contentUri);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
                // Metadata should use a standardized format.
                String ratio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                Log.d("2tdp", "getBucketVideoList: " + ratio);

                boolean check = false;
                if (lstBucket.isEmpty()) {
                    lstVideo = new ArrayList<>();
                    lstVideo.add(new VideoModel(id, title, artist, duration, size, album, data, contentUri.toString(), ratio, false));
                    if (bucket != null) {
                        lstBucket.add(new BucketVideoModel(lstVideo, bucket));
                    } else {
                        lstBucket.add(new BucketVideoModel(lstVideo, ""));
                    }
                } else {
                    for (int i = 0; i < lstBucket.size(); i++) {
                        if (bucket == null) {
                            lstBucket.get(i).getLstVid().add(new VideoModel(id, title, artist, duration, size, album, data, contentUri.toString(), ratio, false));
                            check = true;
                            break;
                        }
                        if (bucket.equals(lstBucket.get(i).getBucket())) {
                            lstBucket.get(i).getLstVid().add(new VideoModel(id, title, artist, duration, size, album, data, contentUri.toString(), ratio, false));
                            check = true;
                            break;
                        }
                    }
                    if (!check) {
                        lstVideo = new ArrayList<>();
                        lstVideo.add(new VideoModel(id, title, artist, duration, size, album, data, contentUri.toString(), ratio, false));
                        lstBucket.add(new BucketVideoModel(lstVideo, bucket));
                    }
                }
            }
        }
        return lstBucket;
    }

    public static ArrayList<BucketPictureModel> getBucketPictureList(Activity activity) {

        ArrayList<BucketPictureModel> lstBucket = new ArrayList<>();
        ArrayList<PicModel> lstPic;
        Uri CONTENT_URI;
        String[] COLUMNS;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            CONTENT_URI = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
            COLUMNS = EXTERNAL_COLUMNS_PIC_API_Q;
        } else {
            CONTENT_URI = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            COLUMNS = EXTERNAL_COLUMNS_PIC;
        }

        try (Cursor cursor = activity.getContentResolver().query(
                CONTENT_URI,
                COLUMNS,
                null,
                null,
                MediaStore.Images.Media.DEFAULT_SORT_ORDER)) {
            int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
            int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.TITLE);
            int dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED);
            int bucketColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
            int heightColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT);
            int widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH);
            int sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
            int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);

            while (cursor.moveToNext()) {
                String id = cursor.getString(idColumn);
                String title = cursor.getString(titleColumn);
                String date = cursor.getString(dateColumn);
                String bucket = cursor.getString(bucketColumn);
                String height = cursor.getString(heightColumn);
                String width = cursor.getString(widthColumn);
                String size = cursor.getString(sizeColumn);
                String data = cursor.getString(dataColumn);

                Uri contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, Long.parseLong(id));

                boolean check = false;
                if (lstBucket.isEmpty()) {
                    lstPic = new ArrayList<>();
                    if (bucket != null) {
                        lstPic.add(new PicModel(id, title, date, bucket, height, width, size, data, contentUri.toString(), false));
                        lstBucket.add(new BucketPictureModel(lstPic, bucket));
                    } else {
                        lstPic.add(new PicModel(id, title, date, "", height, width, size, data, contentUri.toString(), false));
                        lstBucket.add(new BucketPictureModel(lstPic, ""));
                    }
                } else {
                    for (int i = 0; i < lstBucket.size(); i++) {
                        if (bucket == null) {
                            lstBucket.get(i).getLstPic().add(new PicModel(id, title, date, "", height, width, size, data, contentUri.toString(), false));
                            check = true;
                            break;
                        }
                        if (bucket.equals(lstBucket.get(i).getBucket())) {
                            lstBucket.get(i).getLstPic().add(new PicModel(id, title, date, bucket, height, width, size, data, contentUri.toString(), false));
                            check = true;
                            break;
                        }
                    }
                    if (!check) {
                        lstPic = new ArrayList<>();
                        lstPic.add(new PicModel(id, title, date, bucket, height, width, size, data, contentUri.toString(), false));
                        lstBucket.add(new BucketPictureModel(lstPic, bucket));
                    }
                }
            }
        }
        return lstBucket;
    }
}
