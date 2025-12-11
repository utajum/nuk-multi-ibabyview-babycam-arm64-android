package com.estagreen.GestureBaseView;

import android.graphics.PointF;
import android.view.MotionEvent;

/* loaded from: classes.dex */
public class VectorF {
    public float angle;
    public float length;
    public final PointF start = new PointF();
    public final PointF end = new PointF();

    public void calculateEndPoint() {
        this.end.x = (((float) Math.cos(this.angle)) * this.length) + this.start.x;
        this.end.y = (((float) Math.sin(this.angle)) * this.length) + this.start.y;
    }

    public void setStart(PointF p) {
        this.start.x = p.x;
        this.start.y = p.y;
    }

    public void setEnd(PointF p) {
        this.end.x = p.x;
        this.end.y = p.y;
    }

    public void set(MotionEvent event) {
        this.start.x = event.getX(0);
        this.start.y = event.getY(0);
        this.end.x = event.getX(1);
        this.end.y = event.getY(1);
    }

    public void calculateLength() {
        this.length = MathUtils.distance(this.start, this.end);
    }

    public void calculateAngle() {
        this.angle = MathUtils.angle(this.start, this.end);
    }
}
