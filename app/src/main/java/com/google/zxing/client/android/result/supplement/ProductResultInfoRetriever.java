package com.google.zxing.client.android.result.supplement;

import android.content.Context;
import android.os.Handler;
import android.util.Log;
import android.widget.TextView;
import com.es.nuk.ibabyview.DP2PContext;
import com.google.zxing.client.android.AndroidHttpClient;
import com.google.zxing.client.android.LocaleManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;

/* loaded from: classes.dex */
final class ProductResultInfoRetriever extends SupplementalInfoRetriever {
    private final String productID;
    private static final String TAG = ProductResultInfoRetriever.class.getSimpleName();
    private static final String BASE_PRODUCT_URI = "http://www.google." + LocaleManager.getProductSearchCountryTLD() + "/m/products?ie=utf8&oe=utf8&scoring=p&source=zxing&q=";
    private static final Pattern PRODUCT_NAME_PRICE_PATTERN = Pattern.compile("owb63p\">([^<]+).+zdi3pb\">([^<]+)");

    ProductResultInfoRetriever(TextView textView, String productID, Handler handler, Context context) {
        super(textView, handler, context);
        this.productID = productID;
    }

    @Override // com.google.zxing.client.android.result.supplement.SupplementalInfoRetriever
    void retrieveSupplementalInfo() throws InterruptedException, IOException {
        String encodedProductID = URLEncoder.encode(this.productID, "UTF-8");
        String uri = String.valueOf(BASE_PRODUCT_URI) + encodedProductID;
        HttpUriRequest head = new HttpGet(uri);
        AndroidHttpClient client = AndroidHttpClient.newInstance(null);
        HttpResponse response = client.execute(head);
        int status = response.getStatusLine().getStatusCode();
        if (status == 200) {
            String content = consume(response.getEntity());
            Matcher matcher = PRODUCT_NAME_PRICE_PATTERN.matcher(content);
            if (matcher.find()) {
                append(matcher.group(1));
                append(matcher.group(2));
            }
            setLink(uri);
        }
    }

    private static String consume(HttpEntity entity) throws IOException {
        Log.d(TAG, "Consuming entity");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream in = null;
        try {
            try {
                in = entity.getContent();
                byte[] buffer = new byte[DP2PContext.MAX_SIZE_IOCTRL_BUF];
                while (true) {
                    int bytesRead = in.read(buffer);
                    if (bytesRead <= 0) {
                        break;
                    }
                    out.write(buffer, 0, bytesRead);
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                    }
                }
            } catch (IOException ioe) {
                Log.w(TAG, ioe);
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e2) {
                    }
                }
            }
            try {
                return new String(out.toByteArray(), "UTF-8");
            } catch (UnsupportedEncodingException uee) {
                throw new IllegalStateException(uee);
            }
        } catch (Throwable th) {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e3) {
                }
            }
            throw th;
        }
    }
}
