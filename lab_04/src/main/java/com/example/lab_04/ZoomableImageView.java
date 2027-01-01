package com.example.lab_04;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.appcompat.widget.AppCompatImageView;

public class ZoomableImageView extends AppCompatImageView {

    private final Matrix matrix = new Matrix();

    private float scaleFactor = 1f;
    private float lastX;
    private float lastY;

    private boolean isDragging = false;

    private final float minScale = 1f;
    private final float maxScale = 5f;

    private ScaleGestureDetector scaleDetector;

    public ZoomableImageView(Context context) {
        super(context);
        init(context);
    }

    public ZoomableImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ZoomableImageView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {

        setScaleType(ScaleType.MATRIX);

        scaleDetector = new ScaleGestureDetector(
                context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {

                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {

                        float factor = detector.getScaleFactor();

                        float newScale = scaleFactor * factor;

                        if (newScale > maxScale) {
                            factor = maxScale / scaleFactor;
                        } else if (newScale < minScale) {
                            factor = minScale / scaleFactor;
                        }

                        matrix.postScale(
                                factor,
                                factor,
                                detector.getFocusX(),
                                detector.getFocusY()
                        );

                        scaleFactor *= factor;

                        setImageMatrix(matrix);

                        return true;
                    }
                }
        );
    }

    @Override
    protected void onSizeChanged(
            int w,
            int h,
            int oldw,
            int oldh
    ) {
        super.onSizeChanged(w, h, oldw, oldh);
        fitImageToScreen();
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);

        if (getWidth() > 0 && getHeight() > 0) {
            fitImageToScreen();
        }
    }

    private void fitImageToScreen() {

        Drawable drawable = getDrawable();

        if (drawable == null ||
                getWidth() == 0 ||
                getHeight() == 0) {
            return;
        }

        float imageWidth = drawable.getIntrinsicWidth();
        float imageHeight = drawable.getIntrinsicHeight();

        if (imageWidth <= 0 || imageHeight <= 0) {
            return;
        }

        float viewWidth = getWidth();
        float viewHeight = getHeight();

        // Fit image inside the screen
        float scale = Math.min(
                viewWidth / imageWidth,
                viewHeight / imageHeight
        );

        float dx = (viewWidth - imageWidth * scale) / 2f;
        float dy = (viewHeight - imageHeight * scale) / 2f;

        matrix.reset();

        matrix.postScale(scale, scale);
        matrix.postTranslate(dx, dy);

        scaleFactor = 1f;

        setImageMatrix(matrix);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        scaleDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                lastX = event.getX();
                lastY = event.getY();

                isDragging = true;

                return true;

            case MotionEvent.ACTION_MOVE:

                if (isDragging && !scaleDetector.isInProgress()
                        && event.getPointerCount() == 1) {

                    float dx = event.getX() - lastX;
                    float dy = event.getY() - lastY;

                    matrix.postTranslate(dx, dy);

                    setImageMatrix(matrix);

                    lastX = event.getX();
                    lastY = event.getY();
                }

                return true;

            case MotionEvent.ACTION_POINTER_DOWN:

                isDragging = false;
                return true;

            case MotionEvent.ACTION_POINTER_UP:

                if (event.getPointerCount() > 2) {
                    int remainingIndex = event.getActionIndex() == 0 ? 1 : 0;

                    lastX = event.getX(remainingIndex);
                    lastY = event.getY(remainingIndex);
                    isDragging = true;
                } else {
                    isDragging = false;
                }

                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:

                isDragging = false;
                performClick();

                return true;
        }

        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
