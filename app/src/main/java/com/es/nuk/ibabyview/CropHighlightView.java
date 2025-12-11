package com.es.nuk.ibabyview;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;

/* loaded from: classes.dex */
public class CropHighlightView {
    public static final int GROW_BOTTOM_EDGE = 16;
    public static final int GROW_LEFT_EDGE = 2;
    public static final int GROW_NONE = 1;
    public static final int GROW_RIGHT_EDGE = 4;
    public static final int GROW_TOP_EDGE = 8;
    public static final int MOVE = 32;
    private static final String TAG = "HighlightView";
    int isEnable;
    View mContext;
    RectF mCropRect;
    Rect mDrawRect;
    boolean mHidden;
    private RectF mImageRect;
    private float mInitialAspectRatio;
    boolean mIsFocused;
    Matrix mMatrix;
    private Drawable mResizeDrawableDiagonal;
    private Drawable mResizeDrawableHeight;
    private Drawable mResizeDrawableWidth;
    private ModifyMode mMode = ModifyMode.None;
    private boolean mMaintainAspectRatio = false;
    private boolean mCircle = false;
    private final Paint mFocusPaint = new Paint();
    private final Paint mNoFocusPaint = new Paint();
    private final Paint mOutlinePaint = new Paint();

    enum ModifyMode {
        None,
        Move,
        Grow;

        /* renamed from: values, reason: to resolve conflict with enum method */
        public static ModifyMode[] valuesCustom() {
            ModifyMode[] modifyModeArrValuesCustom = values();
            int length = modifyModeArrValuesCustom.length;
            ModifyMode[] modifyModeArr = new ModifyMode[length];
            System.arraycopy(modifyModeArrValuesCustom, 0, modifyModeArr, 0, length);
            return modifyModeArr;
        }
    }

    public CropHighlightView(View ctx) {
        this.mContext = ctx;
    }

    public CropHighlightView() {
    }

    private void init() {
        Resources resources = this.mContext.getResources();
        this.mResizeDrawableWidth = resources.getDrawable(R.drawable.camera_crop_width);
        this.mResizeDrawableHeight = resources.getDrawable(R.drawable.camera_crop_height);
        this.mResizeDrawableDiagonal = resources.getDrawable(R.drawable.indicator_autocrop);
    }

    public boolean hasFocus() {
        return this.mIsFocused;
    }

    public void setFocus(boolean f) {
        this.mIsFocused = f;
    }

    public void setHidden(boolean hidden) {
        this.mHidden = hidden;
    }

    public int getIsEnable() {
        return this.isEnable;
    }

    public void setIsEnable(int isEnable) {
        this.isEnable = isEnable;
    }

    protected void draw(Canvas canvas, int i) {
        if (!this.mHidden) {
            canvas.save();
            Path path = new Path();
            if (!hasFocus()) {
                switch (i) {
                    case 1:
                        if (this.isEnable == 0) {
                            this.mOutlinePaint.setARGB(125, 0, 0, 0);
                            break;
                        } else {
                            this.mOutlinePaint.setARGB(125, 0, 153, 255);
                            break;
                        }
                    case 2:
                        if (this.isEnable == 0) {
                            this.mOutlinePaint.setARGB(125, 0, 0, 0);
                            break;
                        } else {
                            this.mOutlinePaint.setARGB(125, 102, 255, 102);
                            break;
                        }
                    case 3:
                        if (this.isEnable == 0) {
                            this.mOutlinePaint.setARGB(125, 0, 0, 0);
                            break;
                        } else {
                            this.mOutlinePaint.setARGB(125, 255, 204, 51);
                            break;
                        }
                    case 4:
                        if (this.isEnable == 0) {
                            this.mOutlinePaint.setARGB(125, 0, 0, 0);
                            break;
                        } else {
                            this.mOutlinePaint.setARGB(125, 153, 153, 255);
                            break;
                        }
                    default:
                        this.mOutlinePaint.setARGB(125, 0, 0, 0);
                        break;
                }
                canvas.drawRect(this.mDrawRect, this.mOutlinePaint);
                return;
            }
            Rect viewDrawingRect = new Rect();
            this.mContext.getDrawingRect(viewDrawingRect);
            if (this.mCircle) {
                float width = this.mDrawRect.width();
                float height = this.mDrawRect.height();
                path.addCircle(this.mDrawRect.left + (width / 2.0f), this.mDrawRect.top + (height / 2.0f), width / 2.0f, Path.Direction.CW);
                this.mOutlinePaint.setColor(-1112874);
            } else {
                path.addRect(new RectF(this.mDrawRect), Path.Direction.CW);
                this.mOutlinePaint.setColor(-30208);
            }
            canvas.clipPath(path, Region.Op.DIFFERENCE);
            canvas.drawRect(viewDrawingRect, hasFocus() ? this.mFocusPaint : this.mNoFocusPaint);
            canvas.restore();
            canvas.drawPath(path, this.mOutlinePaint);
            if (this.mMode == ModifyMode.Grow) {
                if (this.mCircle) {
                    int width2 = this.mResizeDrawableDiagonal.getIntrinsicWidth();
                    int height2 = this.mResizeDrawableDiagonal.getIntrinsicHeight();
                    int d = (int) Math.round(Math.cos(0.7853981633974483d) * (this.mDrawRect.width() / 2.0d));
                    int x = ((this.mDrawRect.left + (this.mDrawRect.width() / 2)) + d) - (width2 / 2);
                    int y = ((this.mDrawRect.top + (this.mDrawRect.height() / 2)) - d) - (height2 / 2);
                    this.mResizeDrawableDiagonal.setBounds(x, y, this.mResizeDrawableDiagonal.getIntrinsicWidth() + x, this.mResizeDrawableDiagonal.getIntrinsicHeight() + y);
                    this.mResizeDrawableDiagonal.draw(canvas);
                    return;
                }
                int left = this.mDrawRect.left + 1;
                int right = this.mDrawRect.right + 1;
                int top = this.mDrawRect.top + 4;
                int bottom = this.mDrawRect.bottom + 3;
                int widthWidth = this.mResizeDrawableWidth.getIntrinsicWidth() / 2;
                int widthHeight = this.mResizeDrawableWidth.getIntrinsicHeight() / 2;
                int heightHeight = this.mResizeDrawableHeight.getIntrinsicHeight() / 2;
                int heightWidth = this.mResizeDrawableHeight.getIntrinsicWidth() / 2;
                int xMiddle = this.mDrawRect.left + ((this.mDrawRect.right - this.mDrawRect.left) / 2);
                int yMiddle = this.mDrawRect.top + ((this.mDrawRect.bottom - this.mDrawRect.top) / 2);
                this.mResizeDrawableWidth.setBounds(left - widthWidth, yMiddle - widthHeight, left + widthWidth, yMiddle + widthHeight);
                this.mResizeDrawableWidth.draw(canvas);
                this.mResizeDrawableWidth.setBounds(right - widthWidth, yMiddle - widthHeight, right + widthWidth, yMiddle + widthHeight);
                this.mResizeDrawableWidth.draw(canvas);
                this.mResizeDrawableHeight.setBounds(xMiddle - heightWidth, top - heightHeight, xMiddle + heightWidth, top + heightHeight);
                this.mResizeDrawableHeight.draw(canvas);
                this.mResizeDrawableHeight.setBounds(xMiddle - heightWidth, bottom - heightHeight, xMiddle + heightWidth, bottom + heightHeight);
                this.mResizeDrawableHeight.draw(canvas);
            }
        }
    }

    public ModifyMode getMode() {
        return this.mMode;
    }

    public void setMode(ModifyMode mode) {
        if (mode != this.mMode) {
            this.mMode = mode;
            this.mContext.invalidate();
        }
    }

    public int getHit(float x, float y) {
        Rect r = computeLayout();
        int retval = 1;
        if (this.mCircle) {
            float distX = x - r.centerX();
            float distY = y - r.centerY();
            int distanceFromCenter = (int) Math.sqrt((distX * distX) + (distY * distY));
            int radius = this.mDrawRect.width() / 2;
            int delta = distanceFromCenter - radius;
            if (Math.abs(delta) > 20.0f) {
                if (distanceFromCenter < radius) {
                    return 32;
                }
                return 1;
            }
            if (Math.abs(distY) > Math.abs(distX)) {
                if (distY < 0.0f) {
                    return 8;
                }
                return 16;
            }
            if (distX < 0.0f) {
                return 2;
            }
            return 4;
        }
        boolean verticalCheck = y >= ((float) r.top) - 20.0f && y < ((float) r.bottom) + 20.0f;
        boolean horizCheck = x >= ((float) r.left) - 20.0f && x < ((float) r.right) + 20.0f;
        if (Math.abs(r.left - x) < 20.0f && verticalCheck) {
            retval = 1 | 2;
            Log.v("", "GROW_LEFT_EDGE");
        }
        if (Math.abs(r.right - x) < 20.0f && verticalCheck) {
            retval |= 4;
            Log.v("", "GROW_RIGHT_EDGE");
        }
        if (Math.abs(r.top - y) < 20.0f && horizCheck) {
            retval |= 8;
            Log.v("", "GROW_TOP_EDGE");
        }
        if (Math.abs(r.bottom - y) < 20.0f && horizCheck) {
            retval |= 16;
            Log.v("", "GROW_BOTTOM_EDGE");
        }
        if (retval == 1 && r.contains((int) x, (int) y)) {
            Log.v("", "MOVE");
            return 32;
        }
        return retval;
    }

    void handleMotion(int edge, float dx, float dy) {
        Rect r = computeLayout();
        if (edge != 1) {
            if (edge == 32) {
                moveBy((this.mCropRect.width() / r.width()) * dx, (this.mCropRect.height() / r.height()) * dy);
                return;
            }
            if ((edge & 6) == 0) {
                dx = 0.0f;
            }
            if ((edge & 24) == 0) {
                dy = 0.0f;
            }
            float xDelta = dx * (this.mCropRect.width() / r.width());
            float yDelta = dy * (this.mCropRect.height() / r.height());
            growBy(((edge & 2) != 0 ? -1 : 1) * xDelta, ((edge & 8) == 0 ? 1 : -1) * yDelta);
        }
    }

    void moveBy(float dx, float dy) {
        Rect invalRect = new Rect(this.mDrawRect);
        this.mCropRect.offset(dx, dy);
        this.mCropRect.offset(Math.max(0.0f, this.mImageRect.left - this.mCropRect.left), Math.max(0.0f, this.mImageRect.top - this.mCropRect.top));
        this.mCropRect.offset(Math.min(0.0f, this.mImageRect.right - this.mCropRect.right), Math.min(0.0f, this.mImageRect.bottom - this.mCropRect.bottom));
        this.mDrawRect = computeLayout();
        invalRect.union(this.mDrawRect);
        invalRect.inset(-10, -10);
        this.mContext.invalidate(invalRect);
    }

    void growBy(float dx, float dy) {
        if (this.mMaintainAspectRatio) {
            if (dx != 0.0f) {
                dy = dx / this.mInitialAspectRatio;
            } else if (dy != 0.0f) {
                dx = dy * this.mInitialAspectRatio;
            }
        }
        RectF r = new RectF(this.mCropRect);
        if (dx > 0.0f && r.width() + (2.0f * dx) > this.mImageRect.width()) {
            float adjustment = (this.mImageRect.width() - r.width()) / 2.0f;
            dx = adjustment;
            if (this.mMaintainAspectRatio) {
                dy = dx / this.mInitialAspectRatio;
            }
        }
        if (dy > 0.0f && r.height() + (2.0f * dy) > this.mImageRect.height()) {
            float adjustment2 = (this.mImageRect.height() - r.height()) / 2.0f;
            dy = adjustment2;
            if (this.mMaintainAspectRatio) {
                dx = dy * this.mInitialAspectRatio;
            }
        }
        r.inset(-dx, -dy);
        if (r.width() < 25.0f) {
            r.inset((-(25.0f - r.width())) / 2.0f, 0.0f);
        }
        float heightCap = this.mMaintainAspectRatio ? 25.0f / this.mInitialAspectRatio : 25.0f;
        if (r.height() < heightCap) {
            r.inset(0.0f, (-(heightCap - r.height())) / 2.0f);
        }
        if (r.left < this.mImageRect.left) {
            r.offset(this.mImageRect.left - r.left, 0.0f);
        } else if (r.right > this.mImageRect.right) {
            r.offset(-(r.right - this.mImageRect.right), 0.0f);
        }
        if (r.top < this.mImageRect.top) {
            r.offset(0.0f, this.mImageRect.top - r.top);
        } else if (r.bottom > this.mImageRect.bottom) {
            r.offset(0.0f, -(r.bottom - this.mImageRect.bottom));
        }
        this.mCropRect.set(r);
        this.mDrawRect = computeLayout();
        this.mContext.invalidate();
    }

    public Rect getCropRect() {
        return new Rect((int) this.mCropRect.left, (int) this.mCropRect.top, (int) this.mCropRect.right, (int) this.mCropRect.bottom);
    }

    private Rect computeLayout() {
        RectF r = new RectF(this.mCropRect.left, this.mCropRect.top, this.mCropRect.right, this.mCropRect.bottom);
        return new Rect(Math.round(r.left), Math.round(r.top), Math.round(r.right), Math.round(r.bottom));
    }

    public void invalidate() {
        this.mDrawRect = computeLayout();
    }

    public void setup(Matrix m, Rect imageRect, RectF cropRect, boolean circle, boolean maintainAspectRatio) {
        if (circle) {
            maintainAspectRatio = true;
        }
        this.mMatrix = new Matrix(m);
        this.mCropRect = cropRect;
        this.mImageRect = new RectF(imageRect);
        this.mMaintainAspectRatio = maintainAspectRatio;
        this.mCircle = circle;
        this.mInitialAspectRatio = this.mCropRect.width() / this.mCropRect.height();
        this.mDrawRect = computeLayout();
        this.mFocusPaint.setARGB(0, 50, 50, 50);
        this.mNoFocusPaint.setARGB(125, 50, 50, 50);
        this.mOutlinePaint.setStrokeWidth(3.0f);
        this.mOutlinePaint.setStyle(Paint.Style.FILL);
        this.mOutlinePaint.setAntiAlias(true);
        this.mMode = ModifyMode.None;
        init();
    }
}
