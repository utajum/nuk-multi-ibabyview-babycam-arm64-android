package com.google.zxing.client.android.result.supplement;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/* loaded from: classes.dex */
final class KillerCallable implements Callable<Void> {
    private final Future<?> future;
    private final long timeout;
    private final TimeUnit unit;

    KillerCallable(Future<?> future, long timeout, TimeUnit unit) {
        this.future = future;
        this.timeout = timeout;
        this.unit = unit;
    }

    @Override // java.util.concurrent.Callable
    public Void call() throws ExecutionException, InterruptedException, TimeoutException {
        try {
            this.future.get(this.timeout, this.unit);
            return null;
        } catch (TimeoutException e) {
            this.future.cancel(true);
            return null;
        }
    }
}
