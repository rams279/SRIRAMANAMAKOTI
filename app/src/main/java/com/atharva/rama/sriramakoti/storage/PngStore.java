package com.atharva.rama.sriramakoti.storage;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.AppConstants;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Optional PNG files. Reading the folder and writing images happen on one background thread;
 * callbacks arrive on the main thread.
 */
public final class PngStore {

    /** Draws the image to store. Called on the background thread. */
    public interface ImageSource {
        Bitmap render();
    }

    public interface SaveCallback {
        void onSaved(boolean success);
    }

    public interface ListCallback {
        /** @param fileNames sorted, oldest first; do not modify */
        void onListed(String[] fileNames);
    }

    private static PngStore instance;

    private final ExecutorService io = Executors.newSingleThreadExecutor(
            task -> new Thread(task, "png-store"));
    private final Handler main = new Handler(Looper.getMainLooper());
    private final String appName;
    private final File directory;
    /** Null until the folder has been read. Only used on the background thread. */
    private String[] knownFiles;

    private PngStore(Context context) {
        appName = context.getString(R.string.app_name);
        File pictures = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        directory = new File(pictures != null ? pictures : context.getFilesDir(), appName);
    }

    public static synchronized PngStore getInstance(Context context) {
        if (instance == null) {
            instance = new PngStore(context.getApplicationContext());
        }
        return instance;
    }

    /** Reads the folder on the calling thread. Only for the one-time import of an old count. */
    public int countSavedImages() {
        return listDirectory().length;
    }

    /** Reads the folder again, after any waiting saves. */
    public void listFiles(ListCallback callback) {
        io.execute(() -> {
            String[] files = listDirectory();
            knownFiles = files;
            main.post(() -> callback.onListed(files));
        });
    }

    public void save(ImageSource source, SaveCallback callback) {
        io.execute(() -> {
            boolean saved = write(source);
            main.post(() -> callback.onSaved(saved));
        });
    }

    public File resolveFile(String fileName) {
        return new File(directory, fileName);
    }

    private String[] listDirectory() {
        return PngFileNames.fromDirectoryListing(directory.list());
    }

    private boolean write(ImageSource source) {
        if (!directory.isDirectory() && !directory.mkdirs()) {
            Log.w(AppConstants.LOG_TAG, "Could not create storage directory: " + directory);
            return false;
        }
        if (knownFiles == null) {
            knownFiles = listDirectory();
        }
        String fileName = appName + "_" + System.currentTimeMillis() + "_" + knownFiles.length + ".png";
        File target = resolveFile(fileName);
        Bitmap image = source.render();
        try (FileOutputStream out = new FileOutputStream(target)) {
            if (!image.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                throw new IOException("Could not encode " + target);
            }
        } catch (IOException e) {
            Log.e(AppConstants.LOG_TAG, "Save failed", e);
            if (target.exists() && !target.delete()) {
                Log.w(AppConstants.LOG_TAG, "Could not delete failed save: " + target);
            }
            return false;
        } finally {
            image.recycle();
        }
        knownFiles = PngFileNames.withAdded(knownFiles, fileName);
        return true;
    }
}
