package com.google.zxing.client.android.result.supplement;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;
import com.google.zxing.client.result.ISBNParsedResult;
import com.google.zxing.client.result.ParsedResult;
import com.google.zxing.client.result.ProductParsedResult;
import com.google.zxing.client.result.URIParsedResult;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public abstract class SupplementalInfoRetriever implements Callable<Void> {
    private static ExecutorService executorInstance = null;
    private final Context context;
    private final Handler handler;
    private final WeakReference<TextView> textViewRef;

    abstract void retrieveSupplementalInfo() throws InterruptedException, IOException;

    private static synchronized ExecutorService getExecutorService() {
        if (executorInstance == null) {
            executorInstance = Executors.newCachedThreadPool(new ThreadFactory() { // from class: com.google.zxing.client.android.result.supplement.SupplementalInfoRetriever.1
                @Override // java.util.concurrent.ThreadFactory
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r);
                    t.setDaemon(true);
                    return t;
                }
            });
        }
        return executorInstance;
    }

    public static void maybeInvokeRetrieval(TextView textView, ParsedResult result, Handler handler, Context context) {
        SupplementalInfoRetriever retriever = null;
        if (result instanceof URIParsedResult) {
            retriever = new URIResultInfoRetriever(textView, (URIParsedResult) result, handler, context);
        } else if (result instanceof ProductParsedResult) {
            retriever = new ProductResultInfoRetriever(textView, ((ProductParsedResult) result).getProductID(), handler, context);
        } else if (result instanceof ISBNParsedResult) {
            retriever = new ProductResultInfoRetriever(textView, ((ISBNParsedResult) result).getISBN(), handler, context);
        }
        if (retriever != null) {
            ExecutorService executor = getExecutorService();
            Future<?> future = executor.submit(retriever);
            executor.submit(new KillerCallable(future, 10L, TimeUnit.SECONDS));
        }
    }

    SupplementalInfoRetriever(TextView textView, Handler handler, Context context) {
        this.textViewRef = new WeakReference<>(textView);
        this.handler = handler;
        this.context = context;
    }

    @Override // java.util.concurrent.Callable
    public final Void call() throws InterruptedException, IOException {
        retrieveSupplementalInfo();
        return null;
    }

    final void append(final String newText) throws InterruptedException {
        final TextView textView = this.textViewRef.get();
        if (textView == null) {
            throw new InterruptedException();
        }
        this.handler.post(new Runnable() { // from class: com.google.zxing.client.android.result.supplement.SupplementalInfoRetriever.2
            @Override // java.lang.Runnable
            public void run() {
                Spanned html = Html.fromHtml(String.valueOf(newText) + '\n');
                textView.append(html);
            }
        });
    }

    final void setLink(final String uri) {
        this.textViewRef.get().setOnClickListener(new View.OnClickListener() { // from class: com.google.zxing.client.android.result.supplement.SupplementalInfoRetriever.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(uri));
                intent.addFlags(524288);
                SupplementalInfoRetriever.this.context.startActivity(intent);
            }
        });
    }
}
