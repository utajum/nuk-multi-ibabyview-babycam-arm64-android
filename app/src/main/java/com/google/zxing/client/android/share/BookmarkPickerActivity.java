package com.google.zxing.client.android.share;

import android.app.ListActivity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

/* loaded from: classes.dex */
public final class BookmarkPickerActivity extends ListActivity {
    private static final String[] BOOKMARK_PROJECTION = {"title", "url"};
    private static final String BOOKMARK_SELECTION = "bookmark = 1";
    // Browser.BOOKMARKS_URI was removed in API 23. Using content:// URI directly.
    private static final Uri BOOKMARKS_URI = Uri.parse("content://browser/bookmarks");
    static final int TITLE_COLUMN = 0;
    static final int URL_COLUMN = 1;
    private Cursor cursor = null;

    @Override // android.app.Activity
    protected void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        this.cursor = getContentResolver().query(BOOKMARKS_URI, BOOKMARK_PROJECTION, BOOKMARK_SELECTION, null, null);
        if (this.cursor != null) {
            startManagingCursor(this.cursor);
        }
        setListAdapter(new BookmarkAdapter(this, this.cursor));
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View view, int position, long id) {
        if (this.cursor.moveToPosition(position)) {
            Intent intent = new Intent();
            intent.addFlags(524288);
            intent.putExtra("title", this.cursor.getString(0));
            intent.putExtra("url", this.cursor.getString(1));
            setResult(-1, intent);
        } else {
            setResult(0);
        }
        finish();
    }
}
