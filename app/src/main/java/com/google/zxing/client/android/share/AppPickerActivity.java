package com.google.zxing.client.android.share;

import android.app.ListActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class AppPickerActivity extends ListActivity {
    private final List<String[]> labelsPackages = new ArrayList();

    @Override // android.app.Activity
    protected void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        if (this.labelsPackages.isEmpty()) {
            new LoadPackagesAsyncTask(this).execute(this.labelsPackages);
        }
    }

    @Override // android.app.ListActivity
    protected void onListItemClick(ListView l, View view, int position, long id) {
        if (position >= 0 && position < this.labelsPackages.size()) {
            String url = "market://search?q=pname:" + this.labelsPackages.get(position)[1];
            Intent intent = new Intent();
            intent.addFlags(524288);
            intent.putExtra("url", url);
            setResult(-1, intent);
        } else {
            setResult(0);
        }
        finish();
    }
}
