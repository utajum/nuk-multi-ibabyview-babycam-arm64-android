package com.google.zxing.client.android.result.supplement;

import android.content.Context;
import android.os.Handler;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;
import com.google.zxing.client.android.AndroidHttpClient;
import com.google.zxing.client.result.URIParsedResult;
import java.io.IOException;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpUriRequest;

/* loaded from: classes.dex */
final class URIResultInfoRetriever extends SupplementalInfoRetriever {
    private static final String[] REDIRECTOR_HOSTS = {"http://bit.ly/", "http://tinyurl.com/", "http://tr.im/", "http://goo.gl/", "http://ow.ly/"};
    private final String redirectString;
    private final URIParsedResult result;

    URIResultInfoRetriever(TextView textView, URIParsedResult result, Handler handler, Context context) {
        super(textView, handler, context);
        this.redirectString = context.getString(R.string.msg_redirect);
        this.result = result;
    }

    @Override // com.google.zxing.client.android.result.supplement.SupplementalInfoRetriever
    void retrieveSupplementalInfo() throws InterruptedException, IOException {
        String oldURI = this.result.getURI();
        String newURI = unredirect(oldURI);
        int count = 0;
        while (count < 3 && !oldURI.equals(newURI)) {
            append(String.valueOf(this.redirectString) + ": " + newURI);
            count++;
            oldURI = newURI;
            newURI = unredirect(newURI);
        }
        setLink(newURI);
    }

    private static String unredirect(String uri) throws IOException {
        Header redirect;
        String location;
        if (isRedirector(uri)) {
            HttpUriRequest head = new HttpHead(uri);
            AndroidHttpClient client = AndroidHttpClient.newInstance(null);
            HttpResponse response = client.execute(head);
            int status = response.getStatusLine().getStatusCode();
            return ((status != 301 && status != 302) || (redirect = response.getFirstHeader("Location")) == null || (location = redirect.getValue()) == null) ? uri : location;
        }
        return uri;
    }

    private static boolean isRedirector(String uri) {
        for (String redirectorHost : REDIRECTOR_HOSTS) {
            if (uri.startsWith(redirectorHost)) {
                return true;
            }
        }
        return false;
    }
}
