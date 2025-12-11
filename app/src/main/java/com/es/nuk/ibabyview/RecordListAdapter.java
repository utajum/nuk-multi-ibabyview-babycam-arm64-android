package com.es.nuk.ibabyview;

import android.app.Activity;
import android.content.Context;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class RecordListAdapter extends BaseAdapter {
    private Activity activity;
    private LayoutInflater inflater;
    private ImageLoader loader;
    private SparseArray<ArrayList<String>> objects;

    public RecordListAdapter(Activity activity, Context context, SparseArray<ArrayList<String>> objects) {
        this.objects = objects;
        this.inflater = (LayoutInflater) context.getSystemService("layout_inflater");
        this.loader = new ImageLoader(context);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.objects.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int arg0) {
        return this.objects.get(arg0);
    }

    @Override // android.widget.Adapter
    public long getItemId(int arg0) {
        return arg0;
    }

    @Override // android.widget.Adapter
    public View getView(int arg0, View arg1, ViewGroup arg2) {
        String[] text;
        if (arg1 == null) {
            arg1 = this.inflater.inflate(R.layout.record_cell, (ViewGroup) null);
        }
        if (this.objects.get(arg0).get(0).contains("jpg")) {
            text = this.objects.get(arg0).get(1).split("/");
        } else {
            text = this.objects.get(arg0).get(0).split("/");
        }
        ((TextView) arg1.findViewById(R.id.textView1)).setText(text[text.length - 1].replace(".jpg", ""));
        this.loader.DisplayImage(this.objects.get(arg0).get(0), this.activity, (ImageView) arg1.findViewById(R.id.imageView1));
        return arg1;
    }
}
