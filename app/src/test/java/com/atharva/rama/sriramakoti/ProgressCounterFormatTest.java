package com.atharva.rama.sriramakoti;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ProgressCounterFormatTest {

    @Test
    public void format_showsCountAndGoal() {
        assertEquals("42 / 10000000", ProgressCounterFormat.format(42, Constants.KOTI_GOAL));
    }

    @Test
    public void format_clampsNegativeCountToZero() {
        assertEquals("0 / 10000000", ProgressCounterFormat.format(-5, Constants.KOTI_GOAL));
    }
}