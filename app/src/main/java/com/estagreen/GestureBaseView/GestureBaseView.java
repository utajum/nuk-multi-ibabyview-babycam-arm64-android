package com.estagreen.GestureBaseView;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.View;
import java.io.InputStream;

/* loaded from: classes.dex */
public class GestureBaseView extends GLSurfaceView implements SurfaceHolder.Callback {
    public static final String GLOBAL_NS = "http://schemas.android.com/apk/res/android";
    public static final String LOCAL_NS = "http://schemas.polites.com/android";
    protected boolean bSupportGesture;
    private Bitmap bitmap;
    private float centerX;
    private float centerY;
    private int displayHeight;
    private int displayWidth;
    private GestureImageViewListener gestureImageViewListener;
    private GestureBaseViewTouchListener gestureImageViewTouchListener;
    protected float hHeight;
    protected float hWidth;
    private int lastOrientation;
    private boolean layout;
    private Handler mRedrawHandler;
    private float maxScale;
    private float minScale;
    private Paint paint;
    private boolean recycle;
    private int resId;
    protected float rotation;
    protected float scale;
    protected float scaleAdjust;
    private float startingScale;
    private Context theContext;
    private boolean viewSet;
    protected float x;
    protected float y;

    public GestureBaseView(Context context, AttributeSet attrs, int defStyle) {
        this(context, attrs);
        this.theContext = context;
    }

    public GestureBaseView(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        super(context, attrs);
        this.bSupportGesture = false;
        this.x = 0.0f;
        this.y = 0.0f;
        this.layout = false;
        this.viewSet = false;
        this.scaleAdjust = 1.0f;
        this.startingScale = 1.0f;
        this.scale = 1.0f;
        this.maxScale = 5.0f;
        this.minScale = 0.25f;
        this.rotation = 0.0f;
        this.lastOrientation = -1;
        this.resId = -1;
        this.recycle = false;
        this.mRedrawHandler = new Handler() { // from class: com.estagreen.GestureBaseView.GestureBaseView.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                GestureBaseView.this.invalidate();
            }
        };
        this.theContext = context;
        setImageResource(attrs.getAttributeResourceValue(GLOBAL_NS, "src", -1));
        setMinScale(attrs.getAttributeFloatValue(LOCAL_NS, "min-scale", this.minScale));
        setMaxScale(attrs.getAttributeFloatValue(LOCAL_NS, "max-scale", this.maxScale));
    }

    public GestureBaseView(Context context) {
        super(context);
        this.bSupportGesture = false;
        this.x = 0.0f;
        this.y = 0.0f;
        this.layout = false;
        this.viewSet = false;
        this.scaleAdjust = 1.0f;
        this.startingScale = 1.0f;
        this.scale = 1.0f;
        this.maxScale = 5.0f;
        this.minScale = 0.25f;
        this.rotation = 0.0f;
        this.lastOrientation = -1;
        this.resId = -1;
        this.recycle = false;
        this.mRedrawHandler = new Handler() { // from class: com.estagreen.GestureBaseView.GestureBaseView.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                GestureBaseView.this.invalidate();
            }
        };
        this.theContext = context;
    }

    @Override // android.view.SurfaceView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (this.bitmap == null) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }
        int orientation = getResources().getConfiguration().orientation;
        if (orientation == 2) {
            this.displayHeight = View.MeasureSpec.getSize(heightMeasureSpec);
            float ratio = this.bitmap.getWidth() / this.bitmap.getHeight();
            this.displayWidth = Math.round(this.displayHeight * ratio);
        } else {
            this.displayWidth = View.MeasureSpec.getSize(widthMeasureSpec);
            float ratio2 = this.bitmap.getHeight() / this.bitmap.getWidth();
            this.displayHeight = Math.round(this.displayWidth * ratio2);
        }
        setMeasuredDimension(this.displayWidth, this.displayHeight);
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) {
            setupCanvas(this.displayWidth, this.displayHeight, getResources().getConfiguration().orientation);
        }
    }

    protected void setupCanvas(int measuredWidth, int measuredHeight, int orientation) {
        if (this.bSupportGesture) {
            if (this.lastOrientation != orientation) {
                this.layout = false;
                this.lastOrientation = orientation;
            }
            if (this.bitmap != null && !this.layout) {
                int imageWidth = this.bitmap.getWidth();
                int imageHeight = this.bitmap.getHeight();
                this.hWidth = imageWidth / 2.0f;
                this.hHeight = imageHeight / 2.0f;
                if (orientation == 2) {
                    this.displayHeight = measuredHeight;
                    float ratio = this.bitmap.getWidth() / imageHeight;
                    this.displayWidth = Math.round(this.displayHeight * ratio);
                    this.startingScale = this.displayHeight / imageHeight;
                } else {
                    this.displayWidth = measuredWidth;
                    float ratio2 = this.bitmap.getHeight() / imageWidth;
                    this.displayHeight = Math.round(this.displayWidth * ratio2);
                    this.startingScale = this.displayWidth / imageWidth;
                }
                this.scaleAdjust = this.startingScale;
                this.centerX = measuredWidth / 2.0f;
                this.centerY = measuredHeight / 2.0f;
                this.x = this.centerX;
                this.y = this.centerY;
                this.gestureImageViewTouchListener = new GestureBaseViewTouchListener(this, measuredWidth, measuredHeight);
                this.gestureImageViewTouchListener.setMinScale(this.minScale);
                this.gestureImageViewTouchListener.setMaxScale(this.maxScale);
                setOnTouchListener(this.gestureImageViewTouchListener);
                this.layout = true;
                this.viewSet = false;
            }
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.bSupportGesture && this.layout) {
            if (!this.viewSet) {
                this.viewSet = true;
            }
            if (this.bitmap != null && !this.bitmap.isRecycled()) {
                canvas.save();
                float adjustedScale = this.scale * this.scaleAdjust;
                canvas.translate(this.x, this.y);
                if (this.rotation != 0.0f) {
                    canvas.rotate(this.rotation);
                }
                if (adjustedScale != 1.0f) {
                    canvas.scale(adjustedScale, adjustedScale);
                }
                canvas.drawBitmap(this.bitmap, -this.hWidth, -this.hHeight, this.paint);
                canvas.restore();
            }
        }
    }

    @Override // android.opengl.GLSurfaceView, android.view.SurfaceView, android.view.View
    protected void onAttachedToWindow() throws Resources.NotFoundException {
        if (this.resId >= 0 && this.bitmap == null) {
            setImageResource(this.resId);
        }
        super.onAttachedToWindow();
    }

    @Override // android.opengl.GLSurfaceView, android.view.SurfaceView, android.view.View
    protected void onDetachedFromWindow() {
        if (this.recycle && this.bitmap != null && !this.bitmap.isRecycled()) {
            this.bitmap.recycle();
            this.bitmap = null;
        }
        super.onDetachedFromWindow();
    }

    public void setImageBitmap(Bitmap image) {
        this.bitmap = image;
        init();
    }

    public void setImageResource(int id) throws Resources.NotFoundException {
        if (this.bitmap != null) {
            this.bitmap.recycle();
        }
        if (id >= 0) {
            this.recycle = true;
            this.resId = id;
            BitmapFactory.Options opt = new BitmapFactory.Options();
            opt.inPreferredConfig = Bitmap.Config.RGB_565;
            opt.inPurgeable = true;
            opt.inInputShareable = true;
            InputStream is = getResources().openRawResource(this.resId);
            this.bitmap = BitmapFactory.decodeStream(is, null, opt);
            init();
        }
    }

    protected void init() {
        this.paint = new Paint(1);
        this.paint.setAntiAlias(true);
        this.paint.setFilterBitmap(true);
    }

    public int getImageWidth() {
        if (this.bitmap == null) {
            return 0;
        }
        return this.bitmap.getWidth();
    }

    public int getImageHeight() {
        if (this.bitmap == null) {
            return 0;
        }
        return this.bitmap.getHeight();
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void redraw() {
        this.mRedrawHandler.sendEmptyMessage(0);
    }

    public void setMinScale(float min) {
        this.minScale = min;
        if (this.gestureImageViewTouchListener != null) {
            this.gestureImageViewTouchListener.setMinScale(min);
        }
    }

    public void setMaxScale(float max) {
        this.maxScale = max;
        if (this.gestureImageViewTouchListener != null) {
            this.gestureImageViewTouchListener.setMaxScale(max);
        }
    }

    public void setScale(float scale) {
        this.scaleAdjust = scale;
    }

    public float getScale() {
        return this.scaleAdjust;
    }

    @Override // android.view.View
    public float getX() {
        return this.x;
    }

    @Override // android.view.View
    public float getY() {
        return this.y;
    }

    public Paint getPaint() {
        return this.paint;
    }

    public void reset() {
        this.x = this.centerX;
        this.y = this.centerY;
        this.scaleAdjust = this.startingScale;
        redraw();
    }

    @Override // android.view.View
    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public void setGestureImageViewListener(GestureImageViewListener pinchImageViewListener) {
        this.gestureImageViewListener = pinchImageViewListener;
    }

    public GestureImageViewListener getGestureImageViewListener() {
        return this.gestureImageViewListener;
    }

    public void setSupportGesture(boolean bEnable) {
        this.bSupportGesture = bEnable;
        setEnabled(bEnable);
    }

    public boolean getSupportGesture() {
        return this.bSupportGesture;
    }
}
