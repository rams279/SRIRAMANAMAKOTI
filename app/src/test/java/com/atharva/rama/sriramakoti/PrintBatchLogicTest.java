package com.atharva.rama.sriramakoti;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PrintBatchLogicTest {

    private static final int CAP = Constants.PRINT_SHEET_CAPACITY;

    @Test
    public void hasNothingToPrint_whenIndexAtOrBeyondTotal() {
        assertTrue(PrintBatchLogic.hasNothingToPrint(10, 10));
        assertTrue(PrintBatchLogic.hasNothingToPrint(11, 10));
        assertFalse(PrintBatchLogic.hasNothingToPrint(0, 5));
    }

    @Test
    public void remainingCount_neverNegative() {
        assertEquals(0, PrintBatchLogic.remainingCount(5, 5));
        assertEquals(3, PrintBatchLogic.remainingCount(7, 10));
    }

    @Test
    public void batchCount_cappedAtSheetCapacity() {
        assertEquals(5, PrintBatchLogic.batchCount(0, 5, CAP));
        assertEquals(CAP, PrintBatchLogic.batchCount(0, CAP + 50, CAP));
        assertEquals(10, PrintBatchLogic.batchCount(100, 110, CAP));
    }

    @Test
    public void needsPartialConfirmation_onlyWhenBelowCapacityButNonZero() {
        assertTrue(PrintBatchLogic.needsPartialSheetConfirmation(0, 100, CAP));
        assertFalse(PrintBatchLogic.needsPartialSheetConfirmation(0, CAP, CAP));
        assertFalse(PrintBatchLogic.needsPartialSheetConfirmation(0, CAP + 1, CAP));
        assertFalse(PrintBatchLogic.needsPartialSheetConfirmation(10, 10, CAP));
    }

    @Test
    public void indexAfterBatch_advancesCursor() {
        assertEquals(1008, PrintBatchLogic.indexAfterBatch(0, 1008));
        assertEquals(15, PrintBatchLogic.indexAfterBatch(10, 5));
    }

    @Test
    public void printGridConstants_matchPlan() {
        assertEquals(Constants.PRINT_SHEET_CAPACITY,
                Constants.PRINT_GRID_COLS * Constants.PRINT_GRID_ROWS);
    }
}