package com.atharva.rama.sriramakoti.capture;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.atharva.rama.sriramakoti.R;
import com.google.mlkit.vision.digitalink.recognition.Ink;

import java.util.ArrayList;
import java.util.List;

/**
 * Touch drawing surface for a single slate; records ink for recognition.
 *
 * <p>Finished strokes are kept in a bitmap, so each touch event only redraws the current stroke.
 */
public class DrawingSlateView extends View {

    private static final float STROKE_WIDTH = 10f;

    private final Paint paint = new Paint();
    private final Path finishedPath = new Path();
    private final Path currentPath = new Path();
    private final List<Ink.Stroke> finishedStrokes = new ArrayList<>();
    private Ink.Stroke.Builder currentStroke;
    private Bitmap finishedImage;
    private Canvas finishedCanvas;

    public DrawingSlateView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setAntiAlias(true);
        paint.setColor(Color.BLUE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        // A round cap makes single taps visible, such as the dot in many Indian scripts.
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(STROKE_WIDTH);
        setMinimumWidth(100);
        setMinimumHeight(200);
        setPadding(5, 10, 5, 10);
        setBackgroundColor(ContextCompat.getColor(context, R.color.colorWhiteB));
    }

    public boolean hasInk() {
        return !finishedStrokes.isEmpty();
    }

    /** Copies the drawing. Call only when {@link #hasInk()} is true. */
    SlateSnapshot snapshot(int slateNumber) {
        Ink.Builder ink = Ink.builder();
        for (Ink.Stroke stroke : finishedStrokes) {
            ink.addStroke(stroke);
        }
        return new SlateSnapshot(slateNumber, ink.build(), finishedPath, paint, getWidth(), getHeight());
    }

    public void clear() {
        finishedPath.reset();
        finishedStrokes.clear();
        dropCurrentStroke();
        if (finishedImage != null) {
            finishedImage.eraseColor(Color.TRANSPARENT);
        }
        invalidate();
    }

    private void dropCurrentStroke() {
        currentPath.reset();
        currentStroke = null;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        if (w <= 0 || h <= 0) {
            finishedImage = null;
            finishedCanvas = null;
            return;
        }
        finishedImage = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        finishedCanvas = new Canvas(finishedImage);
        finishedCanvas.drawPath(finishedPath, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (finishedImage != null) {
            canvas.drawBitmap(finishedImage, 0, 0, null);
        }
        canvas.drawPath(currentPath, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dropCurrentStroke();
                currentPath.moveTo(x, y);
                currentStroke = Ink.Stroke.builder();
                currentStroke.addPoint(Ink.Point.create(x, y, event.getEventTime()));
                return true;
            case MotionEvent.ACTION_MOVE:
                extendStroke(event);
                break;
            case MotionEvent.ACTION_UP:
                extendStroke(event);
                finishStroke();
                break;
            case MotionEvent.ACTION_CANCEL:
                dropCurrentStroke();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    private void extendStroke(MotionEvent event) {
        if (currentStroke == null) {
            return;
        }
        for (int i = 0; i < event.getHistorySize(); i++) {
            addPoint(event.getHistoricalX(i), event.getHistoricalY(i), event.getHistoricalEventTime(i));
        }
        addPoint(event.getX(), event.getY(), event.getEventTime());
    }

    private void addPoint(float x, float y, long time) {
        currentPath.lineTo(x, y);
        currentStroke.addPoint(Ink.Point.create(x, y, time));
    }

    private void finishStroke() {
        if (currentStroke == null) {
            return;
        }
        finishedStrokes.add(currentStroke.build());
        finishedPath.addPath(currentPath);
        if (finishedCanvas != null) {
            finishedCanvas.drawPath(currentPath, paint);
        }
        dropCurrentStroke();
    }
}
