package com.atharva.rama.sriramakoti;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Loads small thumbnails for grid/recycler views without decoding full PNGs on the UI thread.
 */
public final class NamaThumbnailLoader {

    private static final int MAX_DECODE_THREADS = 2;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(
            MAX_DECODE_THREADS,
            new ThreadFactory() {
                private final AtomicInteger count = new AtomicInteger();

                @Override
                public Thread newThread(@NonNull Runnable runnable) {
                    Thread thread = new Thread(runnable, "nama-thumb-" + count.incrementAndGet());
                    thread.setPriority(Thread.NORM_PRIORITY - 1);
                    return thread;
                }
            });

    private static final int CACHE_KB = Math.max(512, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16));

    private static final android.util.LruCache<String, Bitmap> MEMORY_CACHE =
            new android.util.LruCache<String, Bitmap>(CACHE_KB) {
                @Override
                protected int sizeOf(String key, Bitmap bitmap) {
                    return Math.max(1, bitmap.getByteCount() / 1024);
                }
            };

    private NamaThumbnailLoader() {
    }

    public static void load(@NonNull ImageView imageView, @NonNull File file) {
        String path = file.getAbsolutePath();
        imageView.setTag(R.id.nama_image_path, path);

        Bitmap cached = MEMORY_CACHE.get(path);
        if (cached != null && !cached.isRecycled()) {
            imageView.setImageBitmap(cached);
            return;
        }

        cancelPending(imageView);
        imageView.setImageDrawable(null);

        int targetW = Constants.SAVE_IMAGE_WIDTH_PX;
        int targetH = Constants.SAVE_IMAGE_HEIGHT_PX;
        LoadTask task = new LoadTask(imageView, file, targetW, targetH);
        imageView.setTag(R.id.nama_load_task, task);
        EXECUTOR.execute(task);
    }

    public static void cancelPending(@NonNull ImageView imageView) {
        Object tag = imageView.getTag(R.id.nama_load_task);
        if (tag instanceof LoadTask) {
            ((LoadTask) tag).cancel();
        }
        imageView.setTag(R.id.nama_load_task, null);
    }

    public static void clearView(@NonNull ImageView imageView) {
        cancelPending(imageView);
        imageView.setImageDrawable(null);
        imageView.setTag(R.id.nama_image_path, null);
    }

    static Bitmap decodeSampled(@NonNull File file, int reqWidth, int reqHeight) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);

        BitmapFactory.Options decode = new BitmapFactory.Options();
        decode.inSampleSize = BitmapDecodeMath.calculateInSampleSize(
                bounds.outWidth, bounds.outHeight, reqWidth, reqHeight);
        decode.inPreferredConfig = Bitmap.Config.RGB_565;
        decode.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), decode);
    }

    private static final class LoadTask implements Runnable {
        private final WeakReference<ImageView> imageViewRef;
        private final File file;
        private final int targetW;
        private final int targetH;
        private volatile boolean cancelled;

        LoadTask(ImageView imageView, File file, int targetW, int targetH) {
            imageViewRef = new WeakReference<>(imageView);
            this.file = file;
            this.targetW = targetW;
            this.targetH = targetH;
        }

        void cancel() {
            cancelled = true;
        }

        @Override
        public void run() {
            if (cancelled) {
                return;
            }
            Bitmap bitmap = decodeSampled(file, targetW, targetH);
            if (cancelled) {
                return;
            }
            if (bitmap != null) {
                MEMORY_CACHE.put(file.getAbsolutePath(), bitmap);
            }
            MAIN.post(() -> deliver(bitmap));
        }

        private void deliver(Bitmap bitmap) {
            if (cancelled) {
                return;
            }
            ImageView imageView = imageViewRef.get();
            if (imageView == null) {
                return;
            }
            Object pathTag = imageView.getTag(R.id.nama_image_path);
            if (!file.getAbsolutePath().equals(pathTag)) {
                return;
            }
            Object taskTag = imageView.getTag(R.id.nama_load_task);
            if (taskTag != this) {
                return;
            }
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            }
        }
    }
}