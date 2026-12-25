package com.atharva.rama.sriramakoti.progress;

import static org.junit.Assert.assertEquals;

import com.atharva.rama.sriramakoti.common.AppConstants;

import org.junit.Test;

public class ProgressLabelTest {

    @Test
    public void format_showsCountAndGoal() {
        assertEquals("42 / 10000000", ProgressLabel.format(42, AppConstants.KOTI_GOAL));
    }

    @Test
    public void format_showsName() {
        assertEquals("Govinda: 42 / 10000000", ProgressLabel.format("Govinda", 42, AppConstants.KOTI_GOAL));
    }

    @Test
    public void format_clampsNegativeCountToZero() {
        assertEquals("0 / 10000000", ProgressLabel.format(-5, AppConstants.KOTI_GOAL));
    }
}
