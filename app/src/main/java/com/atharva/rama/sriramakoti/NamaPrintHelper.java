package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Prepares and starts system print for one 1008-cell sheet.
 */
public final class NamaPrintHelper {

    private NamaPrintHelper() {
    }

    public static void offerPrint(AppCompatActivity activity) {
        UserPreferences prefs = UserPreferences.getInstance(activity);
        if (!prefs.isSavePngEnabled()) {
            Toast.makeText(activity, R.string.print_requires_png, Toast.LENGTH_LONG).show();
            return;
        }
        SriramaUtility storage = SriramaUtility.getInstance(activity);
        storage.ensureStorageReady();
        String[] all = storage.getFilesList();
        int start = prefs.getLastPrintedIndex();
        if (PrintBatchLogic.hasNothingToPrint(start, all.length)) {
            Toast.makeText(activity, R.string.print_nothing_left, Toast.LENGTH_LONG).show();
            return;
        }
        int remaining = PrintBatchLogic.remainingCount(start, all.length);
        if (PrintBatchLogic.needsPartialSheetConfirmation(start, all.length, Constants.PRINT_SHEET_CAPACITY)) {
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.print_partial_title)
                    .setMessage(activity.getString(R.string.print_partial_message, remaining))
                    .setPositiveButton(android.R.string.ok, (d, w) ->
                            startPrintJob(activity, storage, all, start, remaining))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            int batch = PrintBatchLogic.batchCount(start, all.length, Constants.PRINT_SHEET_CAPACITY);
            startPrintJob(activity, storage, all, start, batch);
        }
    }

    private static void startPrintJob(AppCompatActivity activity, SriramaUtility storage,
                                      String[] all, int start, int count) {
        List<File> files = new ArrayList<>();
        for (int i = start; i < start + count && i < all.length; i++) {
            files.add(storage.resolveFile(all[i]));
        }
        final int newIndex = start + files.size();
        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(activity, R.string.print_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }
        printManager.print(
                activity.getString(R.string.print_job_name),
                new SheetPrintAdapter(files, () ->
                        UserPreferences.getInstance(activity).setLastPrintedIndex(newIndex)),
                null);
    }

    private static final class SheetPrintAdapter extends PrintDocumentAdapter {
        private final List<File> files;
        private final Runnable onPrinted;

        SheetPrintAdapter(List<File> files, Runnable onPrinted) {
            this.files = files;
            this.onPrinted = onPrinted;
        }

        @Override
        public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                             CancellationSignal cancellationSignal,
                             LayoutResultCallback callback, Bundle extras) {
            if (cancellationSignal.isCanceled()) {
                callback.onLayoutCancelled();
                return;
            }
            PrintDocumentInfo info = new PrintDocumentInfo.Builder("nama_sheet.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build();
            callback.onLayoutFinished(info, true);
        }

        @Override
        public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                            CancellationSignal cancellationSignal, WriteResultCallback callback) {
            try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                NamaSheetPdfBuilder.writeA4Sheet(files, out);
                if (onPrinted != null) {
                    onPrinted.run();
                }
                callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
            } catch (Exception e) {
                callback.onWriteFailed(e.getMessage());
            }
        }
    }
}