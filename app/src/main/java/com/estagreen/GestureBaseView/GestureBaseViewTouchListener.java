package com.estagreen.GestureBaseView;

import android.annotation.SuppressLint;
import android.graphics.PointF;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

@SuppressLint({"NewApi"})
/* loaded from: classes.dex */
public class GestureBaseViewTouchListener implements View.OnTouchListener {
    private float boundaryBottom;
    private float boundaryLeft;
    private float boundaryRight;
    private float boundaryTop;
    private float centerX;
    private float centerY;
    private float currentScale;
    private int displayHeight;
    private int displayWidth;
    private GestureDetector doubleTapDetector;
    private DoubleTapBaseListener doubleTapListener;
    private GestureBaseView image;
    private int imageHeight;
    private GestureImageViewListener imageListener;
    private int imageWidth;
    private float initialDistance;
    private float lastScale;
    private Runnable m_Run;
    private float startingScale;
    private final PointF current = new PointF();
    private final PointF last = new PointF();
    private final PointF next = new PointF();
    private final PointF midpoint = new PointF();
    private final VectorF scaleVector = new VectorF();
    private final VectorF pinchVector = new VectorF();
    boolean touched = false;
    private float maxScale = 5.0f;
    private float minScale = 0.25f;
    private boolean canDragX = false;
    private boolean canDragY = false;
    private boolean multiTouch = false;
    private boolean cliclDown = false;
    private boolean m_RunIsRunning = false;
    private int startX = 0;
    private int startY = 0;

    public GestureBaseViewTouchListener(GestureBaseView image, int displayWidth, int displayHeight) {
        this.lastScale = 1.0f;
        this.currentScale = 1.0f;
        this.boundaryLeft = 0.0f;
        this.boundaryTop = 0.0f;
        this.boundaryRight = 0.0f;
        this.boundaryBottom = 0.0f;
        this.centerX = 0.0f;
        this.centerY = 0.0f;
        this.startingScale = 0.0f;
        this.image = image;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.centerX = displayWidth / 2.0f;
        this.centerY = displayHeight / 2.0f;
        this.imageWidth = image.getImageWidth();
        this.imageHeight = image.getImageHeight();
        this.startingScale = image.getScale();
        this.currentScale = this.startingScale;
        this.lastScale = this.startingScale;
        this.boundaryRight = displayWidth;
        this.boundaryBottom = displayHeight;
        this.boundaryLeft = 0.0f;
        this.boundaryTop = 0.0f;
        this.next.x = image.getX();
        this.next.y = image.getY();
        this.doubleTapListener = new DoubleTapBaseListener(image);
        this.doubleTapDetector = new GestureDetector(this.doubleTapListener);
        this.imageListener = image.getGestureImageViewListener();
        calculateBoundaries();
        this.m_Run = new Runnable() { // from class: com.estagreen.GestureBaseView.GestureBaseViewTouchListener.1
            @Override // java.lang.Runnable
            public void run() {
                if (GestureBaseViewTouchListener.this.cliclDown && GestureBaseViewTouchListener.this.imageListener != null) {
                    GestureBaseViewTouchListener.this.imageListener.m_onLongClick();
                }
                GestureBaseViewTouchListener.this.m_RunIsRunning = false;
            }
        };
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View v, MotionEvent event) {
        if (this.doubleTapDetector.onTouchEvent(event)) {
            this.initialDistance = 0.0f;
            this.lastScale = this.startingScale;
            this.currentScale = this.startingScale;
            this.next.x = this.image.getX();
            this.next.y = this.image.getY();
            calculateBoundaries();
        }
        if (event.getAction() == 1) {
            this.cliclDown = false;
            this.multiTouch = false;
            this.initialDistance = 0.0f;
            this.lastScale = this.currentScale;
            if (!this.canDragX) {
                this.next.x = this.centerX;
            }
            if (!this.canDragY) {
                this.next.y = this.centerY;
            }
            boundCoordinates();
            if (!this.canDragX && !this.canDragY) {
                this.currentScale = this.startingScale;
                this.lastScale = this.currentScale;
            }
            this.image.setScale(this.currentScale);
            this.image.setPosition(this.next.x, this.next.y);
            if (this.imageListener != null) {
                this.imageListener.onScale(this.currentScale);
                this.imageListener.onPosition(this.next.x, this.next.y);
            }
            this.image.redraw();
        } else if (event.getAction() == 0) {
            this.startX = (int) event.getX();
            this.startY = (int) event.getY();
            if (!this.m_RunIsRunning) {
                this.cliclDown = true;
                v.postDelayed(this.m_Run, 1000L);
                this.m_RunIsRunning = true;
            }
            this.last.x = event.getX();
            this.last.y = event.getY();
            if (this.imageListener != null) {
                this.imageListener.onTouch(this.last.x, this.last.y);
            }
            this.touched = true;
        } else if (event.getAction() == 2) {
            int targetX = (int) event.getX();
            int targetY = (int) event.getY();
            if (Math.abs(targetX - this.startX) > 20 || Math.abs(targetY - this.startY) > 20) {
                this.cliclDown = false;
            }
            if (event.getPointerCount() > 1) {
                this.multiTouch = true;
                if (this.initialDistance > 0.0f) {
                    this.pinchVector.set(event);
                    this.pinchVector.calculateLength();
                    float distance = this.pinchVector.length;
                    if (this.initialDistance != distance) {
                        this.currentScale = (distance / this.initialDistance) * this.lastScale;
                        if (this.currentScale > this.maxScale) {
                            this.currentScale = this.maxScale;
                        } else if (this.currentScale < this.minScale) {
                            this.currentScale = this.minScale;
                        }
                        calculateBoundaries();
                        this.scaleVector.length *= this.currentScale;
                        this.scaleVector.calculateEndPoint();
                        this.scaleVector.length /= this.currentScale;
                        this.next.x = this.scaleVector.end.x;
                        this.next.y = this.scaleVector.end.y;
                        this.image.setScale(this.currentScale);
                        this.image.setPosition(this.next.x, this.next.y);
                        if (this.imageListener != null) {
                            this.imageListener.onScale(this.currentScale);
                            this.imageListener.onPosition(this.next.x, this.next.y);
                        }
                        this.image.redraw();
                    }
                } else {
                    this.initialDistance = MathUtils.distance(event);
                    MathUtils.midpoint(event, this.midpoint);
                    this.scaleVector.setStart(this.midpoint);
                    this.scaleVector.setEnd(this.next);
                    this.scaleVector.calculateLength();
                    this.scaleVector.calculateAngle();
                    this.scaleVector.length /= this.lastScale;
                }
            } else if (!this.touched) {
                this.touched = true;
                this.last.x = event.getX();
                this.last.y = event.getY();
                this.next.x = this.image.getX();
                this.next.y = this.image.getY();
            } else if (!this.multiTouch && handleDrag(event.getX(), event.getY())) {
                this.image.redraw();
            }
        }
        return true;
    }

    protected boolean handleDrag(float x, float y) {
        this.current.x = x;
        this.current.y = y;
        float diffX = this.current.x - this.last.x;
        float diffY = this.current.y - this.last.y;
        if (diffX != 0.0f || diffY != 0.0f) {
            if (this.canDragX) {
                this.next.x += diffX;
            }
            if (this.canDragY) {
                this.next.y += diffY;
            }
            boundCoordinates();
            this.last.x = this.current.x;
            this.last.y = this.current.y;
            if (this.canDragX || this.canDragY) {
                this.image.setPosition(this.next.x, this.next.y);
                if (this.imageListener != null) {
                    this.imageListener.onPosition(this.next.x, this.next.y);
                }
                return true;
            }
        }
        return false;
    }

    public void reset() {
        this.currentScale = this.startingScale;
        this.next.x = this.centerX;
        this.next.y = this.centerY;
        calculateBoundaries();
        this.image.setScale(this.currentScale);
        this.image.setPosition(this.next.x, this.next.y);
        this.image.redraw();
    }

    public float getMaxScale() {
        return this.maxScale;
    }

    public void setMaxScale(float maxScale) {
        this.maxScale = maxScale;
    }

    public float getMinScale() {
        return this.minScale;
    }

    public void setMinScale(float minScale) {
        this.minScale = minScale;
    }

    protected void boundCoordinates() {
        if (this.next.x < this.boundaryLeft) {
            this.next.x = this.boundaryLeft;
        } else if (this.next.x > this.boundaryRight) {
            this.next.x = this.boundaryRight;
        }
        if (this.next.y < this.boundaryTop) {
            this.next.y = this.boundaryTop;
        } else if (this.next.y > this.boundaryBottom) {
            this.next.y = this.boundaryBottom;
        }
    }

    protected void calculateBoundaries() {
        int effectiveWidth = Math.round(this.imageWidth * this.currentScale);
        int effectiveHeight = Math.round(this.imageHeight * this.currentScale);
        this.canDragX = effectiveWidth > this.displayWidth;
        this.canDragY = effectiveHeight > this.displayHeight;
        if (this.canDragX) {
            float diff = (effectiveWidth - this.displayWidth) / 2.0f;
            this.boundaryLeft = this.centerX - diff;
            this.boundaryRight = this.centerX + diff;
        }
        if (this.canDragY) {
            float diff2 = (effectiveHeight - this.displayHeight) / 2.0f;
            this.boundaryTop = this.centerY - diff2;
            this.boundaryBottom = this.centerY + diff2;
        }
        Log.i("calculateBoundaries", "currentScale:" + this.currentScale);
    }
}
