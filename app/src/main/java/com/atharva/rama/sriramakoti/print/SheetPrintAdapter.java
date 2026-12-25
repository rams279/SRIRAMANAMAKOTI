package com.atharva.rama.sriramakoti.print;

import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.util.Log;

import com.atharva.rama.sriramakoti.common.AppConstants;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Hands one sheet to the Android print dialog, building it on a background thread. The dialog
 * asks for the sheet for its preview too, so writing it does not mean it was printed.
 */
final class SheetPrintAdapter extends PrintDocumentAdapter {

    private final List<File> images;
    private final Runnable onDialogClosed;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(
            task -> new Thread(task, "print-sheet"));
    private final Handler main = new Handler(Looper.getMainLooper());

    SheetPrintAdapter(List<File> images, Runnable onDialogClosed) {
        this.images = images;
        this.onDialogClosed = onDialogClosed;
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
        callback.onLayoutFinished(info, !newAttributes.equals(oldAttributes));
    }

    @Override
    public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                        CancellationSignal cancellationSignal, WriteResultCallback callback) {
        executor.execute(() -> {
            Runnable answer;
            try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                boolean written = A4SheetPdf.write(images, out, cancellationSignal::isCanceled);
                answer = written
                        ? () -> callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES})
                        : callback::onWriteCancelled;
            } catch (Exception e) {
                Log.e(AppConstants.LOG_TAG, "Could not build the sheet", e);
                answer = () -> callback.onWriteFailed(e.getMessage());
            }
            main.post(answer);
        });
    }

    @Override
    public void onFinish() {
        executor.shutdown();
        onDialogClosed.run();
    }
}
