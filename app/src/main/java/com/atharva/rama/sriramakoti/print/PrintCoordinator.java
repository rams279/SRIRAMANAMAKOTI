package com.atharva.rama.sriramakoti.print;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintJob;
import android.print.PrintManager;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.atharva.rama.sriramakoti.R;
import com.atharva.rama.sriramakoti.common.AppConstants;
import com.atharva.rama.sriramakoti.prefs.AppSettings;
import com.atharva.rama.sriramakoti.storage.PngStore;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Prints the next sheet of images that were not printed yet.
 */
public final class PrintCoordinator {

    /** The job can still be on its way to the printer when the print dialog closes. */
    private static final long JOB_CHECK_DELAY_MS = 500;
    private static final int JOB_CHECKS = 20;

    private PrintCoordinator() {
    }

    public static void offerPrint(AppCompatActivity activity) {
        if (!AppSettings.getInstance(activity).isSavePngEnabled()) {
            Toast.makeText(activity, R.string.print_requires_png, Toast.LENGTH_LONG).show();
            return;
        }
        PngStore.getInstance(activity).listFiles(files -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                offerNextSheet(activity, files);
            }
        });
    }

    private static void offerNextSheet(AppCompatActivity activity, String[] files) {
        int start = AppSettings.getInstance(activity).getLastPrintedIndex();
        if (PrintBatch.hasNothingToPrint(start, files.length)) {
            Toast.makeText(activity, R.string.print_nothing_left, Toast.LENGTH_LONG).show();
            return;
        }
        int count = PrintBatch.batchCount(start, files.length, AppConstants.PRINT_SHEET_CAPACITY);
        if (PrintBatch.needsPartialSheetConfirmation(start, files.length, AppConstants.PRINT_SHEET_CAPACITY)) {
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.print_partial_title)
                    .setMessage(activity.getString(R.string.print_partial_message, count))
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> print(activity, files, start, count))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            print(activity, files, start, count);
        }
    }

    private static void print(AppCompatActivity activity, String[] files, int start, int count) {
        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(activity, R.string.print_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }
        PngStore store = PngStore.getInstance(activity);
        List<File> images = new ArrayList<>(count);
        for (int i = start; i < start + count; i++) {
            images.add(store.resolveFile(files[i]));
        }
        AppSettings settings = AppSettings.getInstance(activity);
        int nextIndex = PrintBatch.indexAfterBatch(start, count);

        PrintJob[] job = new PrintJob[1];
        SheetPrintAdapter adapter = new SheetPrintAdapter(images, () ->
                markPrintedOnceSent(job[0], settings, nextIndex, JOB_CHECKS));
        job[0] = printManager.print(
                activity.getString(R.string.print_job_name),
                adapter,
                new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
    }

    /** Moves on to the next images only when the sheet really went to a printer or a PDF file. */
    private static void markPrintedOnceSent(PrintJob job, AppSettings settings, int nextIndex, int checksLeft) {
        if (job == null || job.isCancelled() || job.isFailed()) {
            return;
        }
        if (job.isQueued() || job.isStarted() || job.isBlocked() || job.isCompleted()) {
            settings.setLastPrintedIndex(nextIndex);
        } else if (checksLeft > 0) {
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> markPrintedOnceSent(job, settings, nextIndex, checksLeft - 1), JOB_CHECK_DELAY_MS);
        }
    }
}
