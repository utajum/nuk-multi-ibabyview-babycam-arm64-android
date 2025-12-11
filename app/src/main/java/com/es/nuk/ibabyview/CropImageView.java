package com.es.nuk.ibabyview;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import com.es.nuk.ibabyview.CropHighlightView;
import java.util.ArrayList;
import java.util.Iterator;

/* compiled from: BaseActivity.java */
/* loaded from: classes.dex */
class CropImageView extends CropImageViewTouchBase {
    private final boolean BEBUG;
    ArrayList<MotionDetectionObject> MotionDetectionObjects;
    private long firstClickTime;
    private boolean isDoubleClick;
    private boolean isMovingType;
    private Context mContext;
    ArrayList<CropHighlightView> mHighlightViews;
    float mLastX;
    float mLastY;
    MotionDetectionObject mMotionDetectionObject;
    int mMotionEdge;
    CropHighlightView mMotionHighlightView;
    private long secondClickTime;
    private int touchCount;

    @Override // com.es.nuk.ibabyview.CropImageViewTouchBase, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
    }

    public CropImageView(Context context) {
        super(context);
        this.BEBUG = false;
        this.mHighlightViews = new ArrayList<>();
        this.mMotionHighlightView = null;
        this.mMotionDetectionObject = null;
        this.firstClickTime = 0L;
        this.secondClickTime = 0L;
        this.touchCount = 0;
        this.isDoubleClick = false;
        this.mContext = context;
    }

    public CropImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.BEBUG = false;
        this.mHighlightViews = new ArrayList<>();
        this.mMotionHighlightView = null;
        this.mMotionDetectionObject = null;
        this.firstClickTime = 0L;
        this.secondClickTime = 0L;
        this.touchCount = 0;
        this.isDoubleClick = false;
        this.mContext = context;
    }

    @Override // com.es.nuk.ibabyview.CropImageViewTouchBase
    protected void zoomTo(float scale, float centerX, float centerY) {
        super.zoomTo(scale, centerX, centerY);
        Iterator<CropHighlightView> it = this.mHighlightViews.iterator();
        while (it.hasNext()) {
            CropHighlightView hv = it.next();
            hv.mMatrix.set(getImageMatrix());
            hv.invalidate();
        }
    }

    @Override // com.es.nuk.ibabyview.CropImageViewTouchBase
    protected void zoomIn() {
        super.zoomIn();
        Iterator<CropHighlightView> it = this.mHighlightViews.iterator();
        while (it.hasNext()) {
            CropHighlightView hv = it.next();
            hv.mMatrix.set(getImageMatrix());
            hv.invalidate();
        }
    }

    @Override // com.es.nuk.ibabyview.CropImageViewTouchBase
    protected void zoomOut() {
        super.zoomOut();
        Iterator<CropHighlightView> it = this.mHighlightViews.iterator();
        while (it.hasNext()) {
            CropHighlightView hv = it.next();
            hv.mMatrix.set(getImageMatrix());
            hv.invalidate();
        }
    }

    @Override // com.es.nuk.ibabyview.CropImageViewTouchBase
    protected void postTranslate(float deltaX, float deltaY) {
        super.postTranslate(deltaX, deltaY);
        for (int i = 0; i < this.mHighlightViews.size(); i++) {
            CropHighlightView hv = this.mHighlightViews.get(i);
            hv.mMatrix.postTranslate(deltaX, deltaY);
            hv.invalidate();
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        BaseActivity cropImage = (BaseActivity) this.mContext;
        if (cropImage.mSaving) {
            return false;
        }
        switch (event.getAction()) {
            case 0:
                if (this.touchCount == 0 || System.currentTimeMillis() - this.firstClickTime < 600) {
                    this.touchCount++;
                }
                Log.v("TAG", "touchCount:" + this.touchCount);
                if (this.touchCount == 1) {
                    this.firstClickTime = System.currentTimeMillis();
                    this.isDoubleClick = false;
                }
                if (this.touchCount == 2) {
                    this.secondClickTime = System.currentTimeMillis();
                }
                if (this.touchCount == 2 && this.secondClickTime - this.firstClickTime <= 600) {
                    this.isDoubleClick = true;
                }
                int i = 0;
                while (true) {
                    if (i >= this.mHighlightViews.size()) {
                        break;
                    } else {
                        CropHighlightView hv = this.mHighlightViews.get(i);
                        int edge = hv.getHit(event.getX(), event.getY());
                        if (edge == 1) {
                            i++;
                        } else {
                            this.mMotionEdge = edge;
                            this.mMotionHighlightView = hv;
                            this.mMotionDetectionObject = this.MotionDetectionObjects.get(i);
                            this.mLastX = event.getX();
                            this.mLastY = event.getY();
                            this.mMotionHighlightView.setMode(edge == 32 ? CropHighlightView.ModifyMode.Move : CropHighlightView.ModifyMode.Grow);
                            break;
                        }
                    }
                }
                break;
            case 1:
                if (this.touchCount >= 2 || System.currentTimeMillis() - this.firstClickTime > 600) {
                    this.touchCount = 0;
                }
                if (this.mMotionHighlightView != null) {
                    this.mMotionHighlightView.setMode(CropHighlightView.ModifyMode.None);
                    if (this.isDoubleClick) {
                        if (this.mMotionHighlightView.getIsEnable() == 0) {
                            this.mMotionHighlightView.setIsEnable(1);
                            this.mMotionDetectionObject.setStatus(1);
                        } else {
                            this.mMotionHighlightView.setIsEnable(0);
                            this.mMotionDetectionObject.setStatus(0);
                        }
                    }
                }
                this.mMotionHighlightView = null;
                break;
            case 2:
                if (this.mMotionHighlightView != null) {
                    this.mMotionHighlightView.handleMotion(this.mMotionEdge, event.getX() - this.mLastX, event.getY() - this.mLastY);
                    this.mLastX = event.getX();
                    this.mLastY = event.getY();
                    ensureVisible(this.mMotionHighlightView);
                    break;
                }
                break;
        }
        switch (event.getAction()) {
            case 1:
                center(true, true);
                break;
            case 2:
                if (getScale() == 1.0f) {
                    center(true, true);
                    break;
                }
                break;
        }
        return true;
    }

    private void ensureVisible(CropHighlightView hv) {
        Rect r = hv.mDrawRect;
        int panDeltaX1 = Math.max(0, this.mLeft - r.left);
        int panDeltaX2 = Math.min(0, this.mRight - r.right);
        int panDeltaY1 = Math.max(0, this.mTop - r.top);
        int panDeltaY2 = Math.min(0, this.mBottom - r.bottom);
        int panDeltaX = panDeltaX1 != 0 ? panDeltaX1 : panDeltaX2;
        int panDeltaY = panDeltaY1 != 0 ? panDeltaY1 : panDeltaY2;
        if (panDeltaX != 0 || panDeltaY != 0) {
            panBy(panDeltaX, panDeltaY);
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int i = 0; i < this.mHighlightViews.size(); i++) {
            this.mHighlightViews.get(i).draw(canvas, i + 1);
        }
    }

    public void add(CropHighlightView hv) {
        this.mHighlightViews.add(hv);
        invalidate();
    }
}
