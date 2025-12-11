package com.es.nuk.ibabyview;

import android.app.Activity;
import android.os.Bundle;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class CropMonitoredActivity extends Activity {
    private final ArrayList<LifeCycleListener> mListeners = new ArrayList<>();

    public interface LifeCycleListener {
        void onActivityCreated(CropMonitoredActivity cropMonitoredActivity);

        void onActivityDestroyed(CropMonitoredActivity cropMonitoredActivity);

        void onActivityPaused(CropMonitoredActivity cropMonitoredActivity);

        void onActivityResumed(CropMonitoredActivity cropMonitoredActivity);

        void onActivityStarted(CropMonitoredActivity cropMonitoredActivity);

        void onActivityStopped(CropMonitoredActivity cropMonitoredActivity);
    }

    public static class LifeCycleAdapter implements LifeCycleListener {
        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityCreated(CropMonitoredActivity activity) {
        }

        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityDestroyed(CropMonitoredActivity activity) {
        }

        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityPaused(CropMonitoredActivity activity) {
        }

        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityResumed(CropMonitoredActivity activity) {
        }

        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityStarted(CropMonitoredActivity activity) {
        }

        @Override // com.es.nuk.ibabyview.CropMonitoredActivity.LifeCycleListener
        public void onActivityStopped(CropMonitoredActivity activity) {
        }
    }

    public void addLifeCycleListener(LifeCycleListener listener) {
        if (!this.mListeners.contains(listener)) {
            this.mListeners.add(listener);
        }
    }

    public void removeLifeCycleListener(LifeCycleListener listener) {
        this.mListeners.remove(listener);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Iterator<LifeCycleListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            LifeCycleListener listener = it.next();
            listener.onActivityCreated(this);
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        Iterator<LifeCycleListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            LifeCycleListener listener = it.next();
            listener.onActivityDestroyed(this);
        }
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        Iterator<LifeCycleListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            LifeCycleListener listener = it.next();
            listener.onActivityStarted(this);
        }
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
        Iterator<LifeCycleListener> it = this.mListeners.iterator();
        while (it.hasNext()) {
            LifeCycleListener listener = it.next();
            listener.onActivityStopped(this);
        }
    }
}
