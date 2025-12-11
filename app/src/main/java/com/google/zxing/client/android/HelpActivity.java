package com.google.zxing.client.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import com.es.nuk.ibabyview.R;

/* loaded from: classes.dex */
public final class HelpActivity extends Activity {
    private static final String BASE_URL = "file:///android_asset/html/";
    public static final String DEFAULT_PAGE = "index.html";
    public static final String REQUESTED_PAGE_KEY = "requested_page_key";
    private static final String WEBVIEW_STATE_PRESENT = "webview_state_present";
    public static final String WHATS_NEW_PAGE = "whatsnew.html";
    private Button backButton;
    private final View.OnClickListener backListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.HelpActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HelpActivity.this.webView.goBack();
        }
    };
    private final View.OnClickListener doneListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.HelpActivity.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HelpActivity.this.finish();
        }
    };
    private final DialogInterface.OnClickListener groupsListener = new DialogInterface.OnClickListener() { // from class: com.google.zxing.client.android.HelpActivity.3
        @Override // android.content.DialogInterface.OnClickListener
        public void onClick(DialogInterface dialogInterface, int i) {
            Intent intent = new Intent("android.intent.action.VIEW", HelpActivity.BUGGY_URI);
            intent.addFlags(524288);
            HelpActivity.this.startActivity(intent);
        }
    };
    private WebView webView;
    private static final String TAG = HelpActivity.class.getSimpleName();
    private static final String[] BUGGY_MODEL_SUBSTRINGS = {"Desire", "Pulse", "Geeksphone", "supersonic"};
    private static final Uri BUGGY_URI = Uri.parse("http://code.google.com/p/zxing/wiki/FrequentlyAskedQuestions");
    private static boolean initialized = false;

    @Override // android.app.Activity
    protected void onCreate(Bundle icicle) {
        String page;
        super.onCreate(icicle);
        setContentView(R.layout.help);
        this.webView = (WebView) findViewById(R.id.help_contents);
        this.webView.setWebViewClient(new HelpClient(this, null));
        Intent intent = getIntent();
        if (icicle != null && icicle.getBoolean(WEBVIEW_STATE_PRESENT, false)) {
            this.webView.restoreState(icicle);
        } else if (intent != null && (page = intent.getStringExtra(REQUESTED_PAGE_KEY)) != null && page.length() > 0) {
            this.webView.loadUrl(BASE_URL + page);
        } else {
            this.webView.loadUrl("file:///android_asset/html/index.html");
        }
        this.backButton = (Button) findViewById(R.id.back_button);
        this.backButton.setOnClickListener(this.backListener);
        View doneButton = findViewById(R.id.done_button);
        doneButton.setOnClickListener(this.doneListener);
        if (!initialized) {
            initialized = true;
            checkBuggyDevice();
        }
    }

    private void checkBuggyDevice() {
        String model = Build.MODEL;
        Log.i(TAG, "Build model is " + model);
        if (model != null) {
            for (String buggyModelSubstring : BUGGY_MODEL_SUBSTRINGS) {
                if (model.contains(buggyModelSubstring)) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setMessage(R.string.msg_buggy);
                    builder.setPositiveButton(R.string.button_ok, this.groupsListener);
                    builder.setNegativeButton(R.string.button_cancel, (DialogInterface.OnClickListener) null);
                    builder.show();
                    return;
                }
            }
        }
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle state) {
        String url = this.webView.getUrl();
        if (url != null && url.length() > 0) {
            this.webView.saveState(state);
            state.putBoolean(WEBVIEW_STATE_PRESENT, true);
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode != 4 || !this.webView.canGoBack()) {
            return super.onKeyDown(keyCode, event);
        }
        this.webView.goBack();
        return true;
    }

    private final class HelpClient extends WebViewClient {
        private HelpClient() {
        }

        /* synthetic */ HelpClient(HelpActivity helpActivity, HelpClient helpClient) {
            this();
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView view, String url) {
            HelpActivity.this.setTitle(view.getTitle());
            HelpActivity.this.backButton.setEnabled(view.canGoBack());
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url.startsWith("file")) {
                return false;
            }
            HelpActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
            return true;
        }
    }
}
