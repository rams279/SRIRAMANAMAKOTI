package com.atharva.rama.sriramakoti.print;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.atharva.rama.sriramakoti.common.AppConstants;

import org.junit.Test;

public class PrintBatchTest {

    private static final int CAP = AppConstants.PRINT_SHEET_CAPACITY;

    @Test
    public void hasNothingToPrint_whenIndexAtOrBeyondTotal() {
        assertTrue(PrintBatch.hasNothingToPrint(10, 10));
        assertTrue(PrintBatch.hasNothingToPrint(11, 10));
        assertFalse(PrintBatch.hasNothingToPrint(0, 5));
    }

    @Test
    public void remainingCount_neverNegative() {
        assertEquals(0, PrintBatch.remainingCount(5, 5));
        assertEquals(3, PrintBatch.remainingCount(7, 10));
    }

    @Test
    public void batchCount_cappedAtSheetCapacity() {
        assertEquals(5, PrintBatch.batchCount(0, 5, CAP));
        assertEquals(CAP, PrintBatch.batchCount(0, CAP + 50, CAP));
        assertEquals(10, PrintBatch.batchCount(100, 110, CAP));
    }

    @Test
    public void needsPartialConfirmation_onlyWhenBelowCapacityButNonZero() {
        assertTrue(PrintBatch.needsPartialSheetConfirmation(0, 100, CAP));
        assertFalse(PrintBatch.needsPartialSheetConfirmation(0, CAP, CAP));
        assertFalse(PrintBatch.needsPartialSheetConfirmation(0, CAP + 1, CAP));
        assertFalse(PrintBatch.needsPartialSheetConfirmation(10, 10, CAP));
    }

    @Test
    public void indexAfterBatch_advancesCursor() {
        assertEquals(1008, PrintBatch.indexAfterBatch(0, 1008));
        assertEquals(15, PrintBatch.indexAfterBatch(10, 5));
    }

    @Test
    public void gridHoldsExactlyOneSheet() {
        assertEquals(CAP, AppConstants.PRINT_GRID_COLS * AppConstants.PRINT_GRID_ROWS);
    }
}
