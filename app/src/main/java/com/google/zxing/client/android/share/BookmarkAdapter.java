package com.google.zxing.client.android.share;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;

/* loaded from: classes.dex */
final class BookmarkAdapter extends BaseAdapter {
    private final Context context;
    private final Cursor cursor;

    public BookmarkAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.cursor.getCount();
    }

    @Override // android.widget.Adapter
    public Object getItem(int index) {
        return null;
    }

    @Override // android.widget.Adapter
    public long getItemId(int index) {
        return index;
    }

    @Override // android.widget.Adapter
    public View getView(int index, View view, ViewGroup viewGroup) {
        LinearLayout layout;
        if (view == null || !(view instanceof LinearLayout)) {
            LayoutInflater factory = LayoutInflater.from(this.context);
            layout = (LinearLayout) factory.inflate(R.layout.bookmark_picker_list_item, viewGroup, false);
        } else {
            layout = (LinearLayout) view;
        }
        this.cursor.moveToPosition(index);
        String title = this.cursor.getString(0);
        ((TextView) layout.findViewById(R.id.bookmark_title)).setText(title);
        String url = this.cursor.getString(1);
        ((TextView) layout.findViewById(R.id.bookmark_url)).setText(url);
        return layout;
    }
}
