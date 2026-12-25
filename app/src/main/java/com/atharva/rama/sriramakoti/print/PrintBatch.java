package com.atharva.rama.sriramakoti.print;

import com.atharva.rama.sriramakoti.common.AppConstants;

/**
 * Selects the next batch to print (up to {@link AppConstants#PRINT_SHEET_CAPACITY} images).
 */
public final class PrintBatch {

    private PrintBatch() {
    }

    public static boolean hasNothingToPrint(int lastPrintedIndex, int totalFiles) {
        return lastPrintedIndex >= totalFiles;
    }

    public static int remainingCount(int lastPrintedIndex, int totalFiles) {
        return Math.max(0, totalFiles - lastPrintedIndex);
    }

    public static int batchCount(int lastPrintedIndex, int totalFiles, int sheetCapacity) {
        return Math.min(remainingCount(lastPrintedIndex, totalFiles), sheetCapacity);
    }

    public static int indexAfterBatch(int startIndex, int printedInBatch) {
        return startIndex + printedInBatch;
    }

    public static boolean needsPartialSheetConfirmation(int lastPrintedIndex, int totalFiles, int sheetCapacity) {
        int remaining = remainingCount(lastPrintedIndex, totalFiles);
        return remaining > 0 && remaining < sheetCapacity;
    }
}
