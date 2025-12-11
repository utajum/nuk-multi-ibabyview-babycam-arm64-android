package com.estagreen.GestureBaseView;

import android.view.GestureDetector;
import android.view.MotionEvent;

/* loaded from: classes.dex */
public class DoubleTapBaseListener extends GestureDetector.SimpleOnGestureListener {
    private GestureBaseView image;

    public DoubleTapBaseListener(GestureBaseView image) {
        this.image = image;
    }

    @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
    public boolean onDoubleTap(MotionEvent e) {
        this.image.reset();
        return true;
    }
}
