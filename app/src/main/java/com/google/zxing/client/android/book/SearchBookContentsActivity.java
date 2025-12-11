package com.google.zxing.client.android.book;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;
import com.google.zxing.client.android.AndroidHttpClient;
import com.google.zxing.client.android.Intents;
import com.google.zxing.client.android.LocaleManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpUriRequest;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class SearchBookContentsActivity extends Activity {
    private static final String USER_AGENT = "ZXing (Android)";
    private TextView headerView;
    private String isbn;
    private NetworkThread networkThread;
    private Button queryButton;
    private EditText queryTextView;
    private ListView resultListView;
    private static final String TAG = SearchBookContentsActivity.class.getSimpleName();
    private static final Pattern TAG_PATTERN = Pattern.compile("\\<.*?\\>");
    private static final Pattern LT_ENTITY_PATTERN = Pattern.compile("&lt;");
    private static final Pattern GT_ENTITY_PATTERN = Pattern.compile("&gt;");
    private static final Pattern QUOTE_ENTITY_PATTERN = Pattern.compile("&#39;");
    private static final Pattern QUOT_ENTITY_PATTERN = Pattern.compile("&quot;");
    private final Handler handler = new Handler() { // from class: com.google.zxing.client.android.book.SearchBookContentsActivity.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int what = message.what;
            if (what == R.id.search_book_contents_failed) {
                SearchBookContentsActivity.this.resetForNewQuery();
                SearchBookContentsActivity.this.headerView.setText(R.string.msg_sbc_failed);
            } else if (what == R.id.search_book_contents_succeeded) {
                try {
                    SearchBookContentsActivity.this.handleSearchResults((JSONObject) message.obj);
                } catch (org.json.JSONException e) {
                    e.printStackTrace();
                }
                SearchBookContentsActivity.this.resetForNewQuery();
            }
        }
    };
    private final View.OnClickListener buttonListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.book.SearchBookContentsActivity.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            SearchBookContentsActivity.this.launchSearch();
        }
    };
    private final View.OnKeyListener keyListener = new View.OnKeyListener() { // from class: com.google.zxing.client.android.book.SearchBookContentsActivity.3
        @Override // android.view.View.OnKeyListener
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (keyCode != 66 || event.getAction() != 0) {
                return false;
            }
            SearchBookContentsActivity.this.launchSearch();
            return true;
        }
    };

    String getISBN() {
        return this.isbn;
    }

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        CookieSyncManager.createInstance(this);
        CookieManager.getInstance().removeExpiredCookie();
        Intent intent = getIntent();
        if (intent == null || !intent.getAction().equals(Intents.SearchBookContents.ACTION)) {
            finish();
            return;
        }
        this.isbn = intent.getStringExtra(Intents.SearchBookContents.ISBN);
        if (LocaleManager.isBookSearchUrl(this.isbn)) {
            setTitle(getString(R.string.sbc_name));
        } else {
            setTitle(String.valueOf(getString(R.string.sbc_name)) + ": ISBN " + this.isbn);
        }
        setContentView(R.layout.search_book_contents);
        this.queryTextView = (EditText) findViewById(R.id.query_text_view);
        String initialQuery = intent.getStringExtra(Intents.SearchBookContents.QUERY);
        if (initialQuery != null && initialQuery.length() > 0) {
            this.queryTextView.setText(initialQuery);
        }
        this.queryTextView.setOnKeyListener(this.keyListener);
        this.queryButton = (Button) findViewById(R.id.query_button);
        this.queryButton.setOnClickListener(this.buttonListener);
        this.resultListView = (ListView) findViewById(R.id.result_list_view);
        LayoutInflater factory = LayoutInflater.from(this);
        this.headerView = (TextView) factory.inflate(R.layout.search_book_contents_header, (ViewGroup) this.resultListView, false);
        this.resultListView.addHeaderView(this.headerView);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.queryTextView.selectAll();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetForNewQuery() {
        this.networkThread = null;
        this.queryTextView.setEnabled(true);
        this.queryTextView.selectAll();
        this.queryButton.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void launchSearch() {
        String query;
        if (this.networkThread == null && (query = this.queryTextView.getText().toString()) != null && query.length() > 0) {
            this.networkThread = new NetworkThread(this.isbn, query, this.handler);
            this.networkThread.start();
            this.headerView.setText(R.string.msg_sbc_searching_book);
            this.resultListView.setAdapter((ListAdapter) null);
            this.queryTextView.setEnabled(false);
            this.queryButton.setEnabled(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSearchResults(JSONObject json) throws JSONException {
        try {
            int count = json.getInt("number_of_results");
            this.headerView.setText("Found " + (count == 1 ? "1 result" : String.valueOf(count) + " results"));
            if (count > 0) {
                JSONArray results = json.getJSONArray("search_results");
                SearchBookContentsResult.setQuery(this.queryTextView.getText().toString());
                List<SearchBookContentsResult> items = new ArrayList<>(count);
                for (int x = 0; x < count; x++) {
                    items.add(parseResult(results.getJSONObject(x)));
                }
                this.resultListView.setOnItemClickListener(new BrowseBookListener(this, items));
                this.resultListView.setAdapter((ListAdapter) new SearchBookContentsAdapter(this, items));
                return;
            }
            String searchable = json.optString("searchable");
            if ("false".equals(searchable)) {
                this.headerView.setText(R.string.msg_sbc_book_not_searchable);
            }
            this.resultListView.setAdapter((ListAdapter) null);
        } catch (JSONException e) {
            Log.w(TAG, "Bad JSON from book search", e);
            this.resultListView.setAdapter((ListAdapter) null);
            this.headerView.setText(R.string.msg_sbc_failed);
        }
    }

    private SearchBookContentsResult parseResult(JSONObject json) throws JSONException {
        String pageNumber;
        String snippet;
        try {
            String pageId = json.getString("page_id");
            String pageNumber2 = json.getString("page_number");
            if (pageNumber2.length() > 0) {
                pageNumber = String.valueOf(getString(R.string.msg_sbc_page)) + ' ' + pageNumber2;
            } else {
                pageNumber = getString(R.string.msg_sbc_unknown_page);
            }
            String snippet2 = json.optString("snippet_text");
            boolean valid = true;
            if (snippet2.length() > 0) {
                snippet = QUOT_ENTITY_PATTERN.matcher(QUOTE_ENTITY_PATTERN.matcher(GT_ENTITY_PATTERN.matcher(LT_ENTITY_PATTERN.matcher(TAG_PATTERN.matcher(snippet2).replaceAll("")).replaceAll("<")).replaceAll(">")).replaceAll("'")).replaceAll("\"");
            } else {
                snippet = String.valueOf('(') + getString(R.string.msg_sbc_snippet_unavailable) + ')';
                valid = false;
            }
            return new SearchBookContentsResult(pageId, pageNumber, snippet, valid);
        } catch (JSONException e) {
            return new SearchBookContentsResult(getString(R.string.msg_sbc_no_page_returned), "", "", false);
        }
    }

    private static final class NetworkThread extends Thread {
        private final Handler handler;
        private final String isbn;
        private final String query;

        NetworkThread(String isbn, String query, Handler handler) {
            this.isbn = isbn;
            this.query = query;
            this.handler = handler;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            URI uri;
            AndroidHttpClient client = null;
            try {
                try {
                    if (this.isbn.startsWith("http://google.com/books?id=")) {
                        int equals = this.isbn.indexOf(61);
                        String volumeId = this.isbn.substring(equals + 1);
                        uri = new URI("http", null, "www.google.com", -1, "/books", "id=" + volumeId + "&jscmd=SearchWithinVolume2&q=" + this.query, null);
                    } else {
                        uri = new URI("http", null, "www.google.com", -1, "/books", "vid=isbn" + this.isbn + "&jscmd=SearchWithinVolume2&q=" + this.query, null);
                    }
                    HttpUriRequest get = new HttpGet(uri);
                    get.setHeader("cookie", getCookie(uri.toString()));
                    AndroidHttpClient client2 = AndroidHttpClient.newInstance(SearchBookContentsActivity.USER_AGENT);
                    HttpResponse response = client2.execute(get);
                    if (response.getStatusLine().getStatusCode() != 200) {
                        Log.w(SearchBookContentsActivity.TAG, "HTTP returned " + response.getStatusLine().getStatusCode() + " for " + uri);
                        Message message = Message.obtain(this.handler, R.id.search_book_contents_failed);
                        message.sendToTarget();
                    } else {
                        HttpEntity entity = response.getEntity();
                        ByteArrayOutputStream jsonHolder = new ByteArrayOutputStream();
                        entity.writeTo(jsonHolder);
                        jsonHolder.flush();
                        JSONObject json = new JSONObject(jsonHolder.toString(getEncoding(entity)));
                        jsonHolder.close();
                        Message message2 = Message.obtain(this.handler, R.id.search_book_contents_succeeded);
                        message2.obj = json;
                        message2.sendToTarget();
                    }
                    if (client2 != null) {
                        client2.close();
                    }
                } catch (Exception e) {
                    Log.w(SearchBookContentsActivity.TAG, "Error accessing book search", e);
                    Message message3 = Message.obtain(this.handler, R.id.search_book_contents_failed);
                    message3.sendToTarget();
                    if (0 != 0) {
                        client.close();
                    }
                }
            } catch (Throwable th) {
                if (0 != 0) {
                    client.close();
                }
                throw th;
            }
        }

        private static String getCookie(String url) {
            String cookie = CookieManager.getInstance().getCookie(url);
            if (cookie == null || cookie.length() == 0) {
                Log.d(SearchBookContentsActivity.TAG, "Book Search cookie was missing or expired");
                HttpUriRequest head = new HttpHead(url);
                AndroidHttpClient client = AndroidHttpClient.newInstance(SearchBookContentsActivity.USER_AGENT);
                try {
                    HttpResponse response = client.execute(head);
                    if (response.getStatusLine().getStatusCode() == 200) {
                        Header[] cookies = response.getHeaders("set-cookie");
                        for (Header theCookie : cookies) {
                            CookieManager.getInstance().setCookie(url, theCookie.getValue());
                        }
                        CookieSyncManager.getInstance().sync();
                        cookie = CookieManager.getInstance().getCookie(url);
                    }
                } catch (IOException e) {
                    Log.w(SearchBookContentsActivity.TAG, "Error setting book search cookie", e);
                }
                client.close();
            }
            return cookie;
        }

        private static String getEncoding(HttpEntity entity) {
            return "windows-1252";
        }
    }
}
