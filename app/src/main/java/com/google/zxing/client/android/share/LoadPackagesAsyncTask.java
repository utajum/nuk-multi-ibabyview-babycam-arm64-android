package com.google.zxing.client.android.share;

import android.R;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/* loaded from: classes.dex */
final class LoadPackagesAsyncTask extends AsyncTask<List<String[]>, Void, List<String[]>> {
    private final AppPickerActivity activity;
    private static final String[] PKG_PREFIX_WHITELIST = {"com.google.android.apps."};
    private static final String[] PKG_PREFIX_BLACKLIST = {"com.android.", "android", "com.google.android.", "com.htc"};

    LoadPackagesAsyncTask(AppPickerActivity activity) {
        this.activity = activity;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public List<String[]> doInBackground(List<String[]>... listArr) {
        List<String[]> labelsPackages = listArr[0];
        PackageManager packageManager = this.activity.getPackageManager();
        List<ApplicationInfo> appInfos = packageManager.getInstalledApplications(0);
        for (ApplicationInfo appInfo : appInfos) {
            CharSequence label = appInfo.loadLabel(packageManager);
            if (label != null) {
                String packageName = appInfo.packageName;
                if (!isHidden(packageName)) {
                    labelsPackages.add(new String[]{label.toString(), packageName});
                }
            }
        }
        Collections.sort(labelsPackages, new ByFirstStringComparator(null));
        return labelsPackages;
    }

    private static boolean isHidden(String packageName) {
        if (packageName == null) {
            return true;
        }
        for (String prefix : PKG_PREFIX_WHITELIST) {
            if (packageName.startsWith(prefix)) {
                return false;
            }
        }
        for (String prefix2 : PKG_PREFIX_BLACKLIST) {
            if (packageName.startsWith(prefix2)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public synchronized void onPostExecute(List<String[]> results) {
        List<String> labels = new ArrayList<>(results.size());
        for (String[] result : results) {
            labels.add(result[0]);
        }
        ListAdapter listAdapter = new ArrayAdapter(this.activity, R.layout.simple_list_item_1, labels);
        this.activity.setListAdapter(listAdapter);
    }

    private static class ByFirstStringComparator implements Comparator<String[]>, Serializable {
        private ByFirstStringComparator() {
        }

        /* synthetic */ ByFirstStringComparator(ByFirstStringComparator byFirstStringComparator) {
            this();
        }

        @Override // java.util.Comparator
        public int compare(String[] o1, String[] o2) {
            return o1[0].compareTo(o2[0]);
        }
    }
}
