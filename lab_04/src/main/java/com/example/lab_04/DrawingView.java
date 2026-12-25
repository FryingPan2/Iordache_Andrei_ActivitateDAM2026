package com.example.lab_04;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {

    private Bitmap bitmap;
    private Canvas drawingCanvas;

    private Paint paint;
    private Paint eraserPreviewPaint;
    private Paint eraserOuterPaint;

    private Path currentPath;

    private final List<DrawAction> actions = new ArrayList<>();

    private boolean eraser = false;
    private boolean currentActionIsEraser = false;

    private int currentColor = 0xFF000000;

    private float pencilSize = 10f;
    private float eraserSize = 20f;

    private float currentSize;
    private float lastX;
    private float lastY;

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        // Eraser circle outline
        eraserPreviewPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eraserPreviewPaint.setColor(0xFF000000);
        eraserPreviewPaint.setStyle(Paint.Style.STROKE);
        eraserPreviewPaint.setStrokeWidth(2f);

        // White outer outline for visibility
        eraserOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        eraserOuterPaint.setColor(0xFFFFFFFF);
        eraserOuterPaint.setStyle(Paint.Style.STROKE);
        eraserOuterPaint.setStrokeWidth(4f);

        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onSizeChanged(
            int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        bitmap = Bitmap.createBitmap(
                w,
                h,
                Bitmap.Config.ARGB_8888
        );

        drawingCanvas = new Canvas(bitmap);

        redraw();
    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (bitmap == null) return;

        // Create a temporary drawing layer.
        // This allows the live eraser to use CLEAR
        // without destroying the View background.

        int saveCount = canvas.saveLayer(
                0,
                0,
                getWidth(),
                getHeight(),
                null
        );

        canvas.drawBitmap(bitmap, 0, 0, null);

        // Draw the current stroke while the finger moves.

        if (currentPath != null) {

            configurePaint(
                    paint,
                    currentActionIsEraser,
                    currentSize,
                    currentColor
            );

            canvas.drawPath(currentPath, paint);

            paint.setXfermode(null);

            // Show the eraser size and position.
            if (currentActionIsEraser) {

                float radius = currentSize / 2f;

                canvas.drawCircle(
                        lastX,
                        lastY,
                        radius,
                        eraserOuterPaint
                );

                canvas.drawCircle(
                        lastX,
                        lastY,
                        radius,
                        eraserPreviewPaint
                );
            }
        }

        canvas.restoreToCount(saveCount);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:

                currentPath = new Path();

                currentPath.moveTo(x, y);

                lastX = x;
                lastY = y;

                // Remember the selected tool and size
                // for this particular stroke.

                currentActionIsEraser = eraser;

                currentSize = eraser
                        ? eraserSize
                        : pencilSize;

                invalidate();

                return true;

            case MotionEvent.ACTION_MOVE:

                if (currentPath != null) {

                    // Smooth drawing movement
                    currentPath.quadTo(
                            lastX,
                            lastY,
                            (x + lastX) / 2f,
                            (y + lastY) / 2f
                    );

                    lastX = x;
                    lastY = y;

                    // Refresh immediately so the user
                    // sees the stroke while drawing.

                    invalidate();
                }

                return true;

            case MotionEvent.ACTION_UP:

                if (currentPath != null) {

                    currentPath.lineTo(x, y);

                    DrawAction action = new DrawAction();

                    action.path = new Path(currentPath);

                    action.color = currentColor;

                    action.width = currentSize;

                    action.isEraser = currentActionIsEraser;

                    actions.add(action);

                    currentPath = null;

                    redraw();
                }

                return true;

            case MotionEvent.ACTION_CANCEL:

                currentPath = null;

                invalidate();

                return true;
        }

        return true;
    }

    private void configurePaint(
            Paint target,
            boolean isEraser,
            float width,
            int color) {

        target.setAntiAlias(true);
        target.setStyle(Paint.Style.STROKE);
        target.setStrokeCap(Paint.Cap.ROUND);
        target.setStrokeJoin(Paint.Join.ROUND);
        target.setStrokeWidth(width);

        if (isEraser) {

            target.setXfermode(
                    new PorterDuffXfermode(
                            PorterDuff.Mode.CLEAR
                    )
            );

        } else {

            target.setColor(color);
            target.setXfermode(null);
        }
    }

    private void redraw() {

        if (bitmap == null || drawingCanvas == null) return;

        bitmap.eraseColor(0x00000000);

        Paint drawPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        for (DrawAction action : actions) {

            configurePaint(
                    drawPaint,
                    action.isEraser,
                    action.width,
                    action.color
            );

            drawingCanvas.drawPath(
                    action.path,
                    drawPaint
            );
        }

        drawPaint.setXfermode(null);

        invalidate();
    }

    // Tool selection

    public void setEraser(boolean enabled) {
        eraser = enabled;
        invalidate();
    }

    public void setColor(int color) {
        currentColor = color;
        eraser = false;
        invalidate();
    }

    // Tool sizes

    public void setPencilSize(float size) {
        pencilSize = size;
    }

    public void setEraserSize(float size) {
        eraserSize = size;
        invalidate();
    }

    // Undo

    public void undo() {

        if (!actions.isEmpty()) {

            actions.remove(actions.size() - 1);

            redraw();
        }
    }

    // Bitmap access

    public Bitmap getBitmap() {
        return bitmap;
    }

    private static class DrawAction {

        Path path;
        int color;
        float width;
        boolean isEraser;
    }
}