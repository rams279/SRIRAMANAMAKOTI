package com.atharva.rama.sriramakoti.gallery;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.AppConstants;
import com.atharva.rama.sriramakoti.common.SampledBitmaps;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Loads small thumbnails for grid/recycler views without decoding PNGs on the UI thread.
 */
final class ThumbnailLoader {

    private static final int MAX_DECODE_THREADS = 2;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicInteger THREAD_COUNT = new AtomicInteger();

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(
            MAX_DECODE_THREADS,
            runnable -> {
                Thread thread = new Thread(runnable, "nama-thumb-" + THREAD_COUNT.incrementAndGet());
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                return thread;
            });

    private static final int CACHE_KB = Math.max(512, (int) (Runtime.getRuntime().maxMemory() / 1024 / 16));

    private static final LruCache<String, Bitmap> MEMORY_CACHE =
            new LruCache<String, Bitmap>(CACHE_KB) {
                @Override
                protected int sizeOf(String key, Bitmap bitmap) {
                    return Math.max(1, bitmap.getByteCount() / 1024);
                }
            };

    private ThumbnailLoader() {
    }

    static void load(@NonNull ImageView imageView, @NonNull File file) {
        cancelPending(imageView);
        String path = file.getAbsolutePath();
        imageView.setTag(R.id.nama_image_path, path);

        Bitmap cached = MEMORY_CACHE.get(path);
        if (cached != null) {
            imageView.setImageBitmap(cached);
            return;
        }

        imageView.setImageDrawable(null);
        LoadTask task = new LoadTask(imageView, file);
        imageView.setTag(R.id.nama_load_task, task);
        EXECUTOR.execute(task);
    }

    static void cancelPending(@NonNull ImageView imageView) {
        Object tag = imageView.getTag(R.id.nama_load_task);
        if (tag instanceof LoadTask) {
            ((LoadTask) tag).cancel();
        }
        imageView.setTag(R.id.nama_load_task, null);
    }

    static void clearView(@NonNull ImageView imageView) {
        cancelPending(imageView);
        imageView.setImageDrawable(null);
        imageView.setTag(R.id.nama_image_path, null);
    }

    private static final class LoadTask implements Runnable {
        private final WeakReference<ImageView> imageViewRef;
        private final File file;
        private volatile boolean cancelled;

        LoadTask(ImageView imageView, File file) {
            imageViewRef = new WeakReference<>(imageView);
            this.file = file;
        }

        void cancel() {
            cancelled = true;
        }

        @Override
        public void run() {
            if (cancelled) {
                return;
            }
            Bitmap bitmap = SampledBitmaps.decode(
                    file, AppConstants.THUMBNAIL_WIDTH_PX, AppConstants.THUMBNAIL_HEIGHT_PX);
            if (bitmap == null) {
                return;
            }
            // Keep the work even if the row scrolled away meanwhile; it may scroll back.
            MEMORY_CACHE.put(file.getAbsolutePath(), bitmap);
            if (!cancelled) {
                MAIN.post(() -> deliver(bitmap));
            }
        }

        private void deliver(Bitmap bitmap) {
            ImageView imageView = imageViewRef.get();
            if (cancelled || imageView == null
                    || imageView.getTag(R.id.nama_load_task) != this
                    || !file.getAbsolutePath().equals(imageView.getTag(R.id.nama_image_path))) {
                return;
            }
            imageView.setImageBitmap(bitmap);
        }
    }
}
