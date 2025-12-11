package com.google.zxing.client.android.book;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.AdapterView;
import com.google.zxing.client.android.LocaleManager;
import java.util.List;

/* loaded from: classes.dex */
final class BrowseBookListener implements AdapterView.OnItemClickListener {
    private final SearchBookContentsActivity activity;
    private final List<SearchBookContentsResult> items;

    BrowseBookListener(SearchBookContentsActivity activity, List<SearchBookContentsResult> items) {
        this.activity = activity;
        this.items = items;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
        String pageId = this.items.get(position - 1).getPageId();
        String query = SearchBookContentsResult.getQuery();
        if (this.activity.getISBN().startsWith("http://google.com/books?id=") && pageId.length() > 0) {
            String uri = this.activity.getISBN();
            int equals = uri.indexOf(61);
            String volumeId = uri.substring(equals + 1);
            String readBookURI = "http://books.google." + LocaleManager.getBookSearchCountryTLD() + "/books?id=" + volumeId + "&pg=" + pageId + "&vq=" + query;
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(readBookURI));
            intent.addFlags(524288);
            this.activity.startActivity(intent);
        }
    }
}
