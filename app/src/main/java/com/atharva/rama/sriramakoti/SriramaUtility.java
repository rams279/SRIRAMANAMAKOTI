package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.util.Log;

import java.io.File;

/**
 * Optional PNG file storage when the user enables saving images.
 */
public final class SriramaUtility {

    private static SriramaUtility instance;

    private final Context appContext;
    private final String appName;
    private String dataDirectory;
    private String[] filesList = new String[0];

    private SriramaUtility(Context context) {
        appContext = context.getApplicationContext();
        appName = appContext.getResources().getString(R.string.app_name);
        initStorageDirectory();
        refreshFileList();
    }

    public static synchronized SriramaUtility getInstance(Context context) {
        if (instance == null) {
            instance = new SriramaUtility(context);
        }
        return instance;
    }

    public synchronized void ensureStorageReady() {
        initStorageDirectory();
        refreshFileList();
    }

    private void initStorageDirectory() {
        File picturesRoot = appContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (picturesRoot == null) {
            picturesRoot = appContext.getFilesDir();
        }
        File appDir = new File(picturesRoot, appName);
        if (!appDir.exists() && !appDir.mkdirs()) {
            Log.w(Constants.LOG_TAG, "Could not create storage directory: " + appDir);
        }
        dataDirectory = appDir.getAbsolutePath() + File.separator;
    }

    private void refreshFileList() {
        File dir = new File(dataDirectory);
        String[] listed = dir.list();
        if (listed == null) {
            filesList = new String[0];
            return;
        }
        filesList = PngFileNameFilter.fromDirectoryListing(listed);
    }

    public int getPngFileCount() {
        refreshFileList();
        return filesList.length;
    }

    public Bitmap getImageBitMap(String fileName) {
        return BitmapFactory.decodeFile(dataDirectory + fileName);
    }

    public synchronized File getNewFile() {
        refreshFileList();
        int seq = filesList.length;
        String fileName = appName + "_" + System.currentTimeMillis() + "_" + seq + ".png";
        File file = new File(dataDirectory, fileName);
        Log.i(Constants.LOG_TAG, "New file: " + file.getAbsolutePath());
        return file;
    }

    public synchronized void onSaveFailed(File partial) {
        if (partial != null && partial.exists() && !partial.delete()) {
            Log.w(Constants.LOG_TAG, "Could not delete failed save: " + partial);
        }
    }

    public String[] getFilesList() {
        refreshFileList();
        return filesList;
    }

    public String getDataDirectory() {
        return dataDirectory;
    }

    public File resolveFile(String fileName) {
        return new File(dataDirectory, fileName);
    }
}