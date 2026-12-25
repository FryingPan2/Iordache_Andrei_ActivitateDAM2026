package com.example.lab_04;


import android.content.Context;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import androidx.appcompat.widget.AppCompatImageView;

public class ZoomImageView extends AppCompatImageView {

    private Matrix matrix = new Matrix();

    private float lastX;
    private float lastY;

    private float userScale = 1f;

    private final float minScale = 1f;
    private final float maxScale = 8f;

    private ScaleGestureDetector scaleDetector;

    private boolean dragging = false;

    public ZoomImageView(Context context) {
        super(context);
        init(context);
    }

    public ZoomImageView(
            Context context,
            AttributeSet attrs) {

        super(context, attrs);
        init(context);
    }

    private void init(Context context) {

        setScaleType(ScaleType.MATRIX);

        scaleDetector = new ScaleGestureDetector(
                context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {

                    @Override
                    public boolean onScale(
                            ScaleGestureDetector detector) {

                        float factor = detector.getScaleFactor();

                        float newScale = userScale * factor;

                        if (newScale < minScale) {
                            factor = minScale / userScale;
                        }

                        if (newScale > maxScale) {
                            factor = maxScale / userScale;
                        }

                        matrix.postScale(
                                factor,
                                factor,
                                detector.getFocusX(),
                                detector.getFocusY()
                        );

                        userScale *= factor;

                        setImageMatrix(matrix);

                        return true;
                    }
                }
        );
    }

    // ------------------------------------------------
    // INITIAL IMAGE POSITION
    // ------------------------------------------------

    @Override
    protected void onSizeChanged(
            int w,
            int h,
            int oldw,
            int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        fitImageToScreen();
    }

    private void fitImageToScreen() {

        if (getDrawable() == null) return;

        float imageWidth = getDrawable().getIntrinsicWidth();
        float imageHeight = getDrawable().getIntrinsicHeight();

        if (imageWidth <= 0 || imageHeight <= 0) return;

        float viewWidth = getWidth();
        float viewHeight = getHeight();

        float scale = Math.min(
                viewWidth / imageWidth,
                viewHeight / imageHeight
        );

        float dx = (viewWidth - imageWidth * scale) / 2f;
        float dy = (viewHeight - imageHeight * scale) / 2f;

        matrix.reset();

        matrix.postScale(scale, scale);

        matrix.postTranslate(dx, dy);

        userScale = 1f;

        setImageMatrix(matrix);
    }

    // ------------------------------------------------
    // TOUCH HANDLING
    // ------------------------------------------------

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        scaleDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                lastX = event.getX();
                lastY = event.getY();

                dragging = true;

                return true;

            case MotionEvent.ACTION_MOVE:

                if (event.getPointerCount() == 1
                        && dragging
                        && !scaleDetector.isInProgress()) {

                    float dx = event.getX() - lastX;
                    float dy = event.getY() - lastY;

                    matrix.postTranslate(dx, dy);

                    setImageMatrix(matrix);

                }

                lastX = event.getX();
                lastY = event.getY();

                return true;

            case MotionEvent.ACTION_POINTER_DOWN:

                dragging = false;

                return true;

            case MotionEvent.ACTION_POINTER_UP:

                if (event.getPointerCount() > 0) {

                    int index = event.getActionIndex() == 0 ? 1 : 0;

                    if (index < event.getPointerCount()) {

                        lastX = event.getX(index);
                        lastY = event.getY(index);
                    }
                }

                dragging = false;

                return true;

            case MotionEvent.ACTION_UP:

            case MotionEvent.ACTION_CANCEL:

                dragging = false;

                return true;
        }

        return true;
    }

    // Reset zoom and position

    public void resetZoom() {
        fitImageToScreen();
    }
}
