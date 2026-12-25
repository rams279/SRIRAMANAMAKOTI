package com.atharva.rama.sriramakoti.common;

/**
 * Created by Rama on 23-04-2016.
 */
public final class AppConstants {
    public static final String LOG_TAG = "SRIRAMA:";
    public static final int IMAGE_PADDING = 1;

    /** Every saved PNG uses exactly these pixel dimensions (all devices). */
    public static final int SAVE_IMAGE_WIDTH_PX = 400;
    public static final int SAVE_IMAGE_HEIGHT_PX = 200;

    /** Gallery cells are about this wide, so thumbnails are decoded at half the saved size. */
    public static final int THUMBNAIL_WIDTH_PX = 200;
    public static final int THUMBNAIL_HEIGHT_PX = 100;

    public static final long KOTI_GOAL = 10_000_000L;

    public static final int PRINT_SHEET_CAPACITY = 1008;
    /** 18 x 56 gives cells close to the 2:1 shape of the images. */
    public static final int PRINT_GRID_COLS = 18;
    public static final int PRINT_GRID_ROWS = 56;

    private AppConstants() {
    }
}
