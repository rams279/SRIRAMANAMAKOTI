package com.atharva.rama.sriramakoti.common;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Keeps content clear of the system bars, which Android 15 and later draw over the app.
 */
public final class ScreenInsets {

    private ScreenInsets() {
    }

    /** Adds whatever bar space is left for this view to the padding from its layout. */
    public static void applyTo(View root) {
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
            return windowInsets;
        });
    }

    /**
     * Widens the side margins of a writing area so that strokes near the screen edge are not taken
     * for the Back swipe. Android lets an app block that swipe on 200dp only, less than two slates.
     */
    public static void keepClearOfBackSwipe(View writingArea) {
        ViewGroup.MarginLayoutParams layout = (ViewGroup.MarginLayoutParams) writingArea.getLayoutParams();
        int left = layout.leftMargin;
        int right = layout.rightMargin;
        ViewCompat.setOnApplyWindowInsetsListener(writingArea, (view, windowInsets) -> {
            Insets swipe = windowInsets.getInsets(WindowInsetsCompat.Type.systemGestures());
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            layout.leftMargin = Math.max(left, swipe.left - bars.left);
            layout.rightMargin = Math.max(right, swipe.right - bars.right);
            view.setLayoutParams(layout);
            return windowInsets;
        });
    }
}
