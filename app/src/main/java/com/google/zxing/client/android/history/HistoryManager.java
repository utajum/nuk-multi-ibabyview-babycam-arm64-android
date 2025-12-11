package com.google.zxing.client.android.history;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.util.Log;
import com.es.nuk.ibabyview.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.Result;
import com.google.zxing.client.android.CaptureActivity;
import com.google.zxing.client.android.Intents;
import com.google.zxing.client.android.PreferencesActivity;
import com.google.zxing.client.android.result.ResultHandler;
import com.tutk.IOTC.AVAPIs;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes.dex */
public final class HistoryManager {
    private static final int MAX_ITEMS = 500;
    private final CaptureActivity activity;
    private static final String TAG = HistoryManager.class.getSimpleName();
    private static final String[] GET_ITEM_COL_PROJECTION = {"text", "display", "format", "timestamp"};
    private static final String[] EXPORT_COL_PROJECTION = {"text", "display", "format", "timestamp"};
    private static final String[] ID_COL_PROJECTION = {"id"};
    private static final DateFormat EXPORT_DATE_TIME_FORMAT = DateFormat.getDateTimeInstance();

    public HistoryManager(CaptureActivity activity) {
        this.activity = activity;
    }

    public AlertDialog buildAlert() {
        SQLiteOpenHelper helper = new DBHelper(this.activity);
        List<Result> items = new ArrayList<>();
        List<String> dialogItems = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            try {
                db = helper.getWritableDatabase();
                cursor = db.query("history", GET_ITEM_COL_PROJECTION, null, null, null, null, "timestamp DESC");
                while (cursor.moveToNext()) {
                    Result result = new Result(cursor.getString(0), null, null, BarcodeFormat.valueOf(cursor.getString(2)), cursor.getLong(3));
                    items.add(result);
                    String display = cursor.getString(1);
                    if (display == null || display.length() == 0) {
                        display = result.getText();
                    }
                    dialogItems.add(display);
                }
            } catch (SQLiteException sqle) {
                Log.w(TAG, "Error while opening database", sqle);
                if (cursor != null) {
                    cursor.close();
                }
                if (db != null) {
                    db.close();
                }
            }
            Resources res = this.activity.getResources();
            dialogItems.add(res.getString(R.string.history_send));
            dialogItems.add(res.getString(R.string.history_clear_text));
            DialogInterface.OnClickListener clickListener = new HistoryClickListener(this, this.activity, items);
            AlertDialog.Builder builder = new AlertDialog.Builder(this.activity);
            builder.setTitle(R.string.history_title);
            builder.setItems((CharSequence[]) dialogItems.toArray(new String[dialogItems.size()]), clickListener);
            return builder.create();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
    }

    public void addHistoryItem(Result result, ResultHandler handler) {
        if (this.activity.getIntent().getBooleanExtra(Intents.Scan.SAVE_HISTORY, true) && !handler.areContentsSecure()) {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this.activity);
            if (!prefs.getBoolean(PreferencesActivity.KEY_REMEMBER_DUPLICATES, false)) {
                deletePrevious(result.getText());
            }
            SQLiteOpenHelper helper = new DBHelper(this.activity);
            try {
                SQLiteDatabase db = helper.getWritableDatabase();
                try {
                    ContentValues values = new ContentValues();
                    values.put("text", result.getText());
                    values.put("format", result.getBarcodeFormat().toString());
                    values.put("display", handler.getDisplayContents().toString());
                    values.put("timestamp", Long.valueOf(System.currentTimeMillis()));
                    db.insert("history", "timestamp", values);
                } finally {
                    db.close();
                }
            } catch (SQLiteException sqle) {
                Log.w(TAG, "Error while opening database", sqle);
            }
        }
    }

    private void deletePrevious(String text) {
        SQLiteOpenHelper helper = new DBHelper(this.activity);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                db.delete("history", "text=?", new String[]{text});
            } finally {
                db.close();
            }
        } catch (SQLiteException sqle) {
            Log.w(TAG, "Error while opening database", sqle);
        }
    }

    public void trimHistory() {
        SQLiteOpenHelper helper = new DBHelper(this.activity);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            Cursor cursor = null;
            try {
                cursor = db.query("history", ID_COL_PROJECTION, null, null, null, null, "timestamp DESC");
                for (int count = 0; count < 500 && cursor.moveToNext(); count++) {
                }
                while (cursor.moveToNext()) {
                    db.delete("history", "id=" + cursor.getString(0), null);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
                db.close();
            }
        } catch (SQLiteException sqle) {
            Log.w(TAG, "Error while opening database", sqle);
        }
    }

    CharSequence buildHistory() {
        StringBuilder historyText = new StringBuilder(AVAPIs.TIME_SPAN_LOSED);
        SQLiteOpenHelper helper = new DBHelper(this.activity);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            Cursor cursor = null;
            try {
                cursor = db.query("history", EXPORT_COL_PROJECTION, null, null, null, null, "timestamp DESC");
                while (cursor.moveToNext()) {
                    for (int col = 0; col < EXPORT_COL_PROJECTION.length; col++) {
                        historyText.append('\"').append(massageHistoryField(cursor.getString(col))).append("\",");
                    }
                    long timestamp = cursor.getLong(EXPORT_COL_PROJECTION.length - 1);
                    historyText.append('\"').append(massageHistoryField(EXPORT_DATE_TIME_FORMAT.format(new Date(timestamp)))).append("\"\r\n");
                }
                return historyText;
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
                db.close();
            }
        } catch (SQLiteException sqle) {
            Log.w(TAG, "Error while opening database", sqle);
            return "";
        }
    }

    static Uri saveHistory(String history) {
        Uri uri = null;
        File bsRoot = new File(Environment.getExternalStorageDirectory(), "BarcodeScanner");
        File historyRoot = new File(bsRoot, "History");
        if (!historyRoot.exists() && !historyRoot.mkdirs()) {
            Log.w(TAG, "Couldn't make dir " + historyRoot);
        } else {
            File historyFile = new File(historyRoot, "history-" + System.currentTimeMillis() + ".csv");
            OutputStreamWriter out = null;
            try {
                out = new OutputStreamWriter(new FileOutputStream(historyFile), Charset.forName("UTF-8"));
                out.write(history);
                uri = Uri.parse("file://" + historyFile.getAbsolutePath());
            } catch (IOException ioe) {
                Log.w(TAG, "Couldn't access file " + historyFile + " due to " + ioe);
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException e) {
                    }
                }
            }
        }
        return uri;
    }

    private static String massageHistoryField(String value) {
        return value.replace("\"", "\"\"");
    }

    void clearHistory() {
        SQLiteOpenHelper helper = new DBHelper(this.activity);
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            try {
                db.delete("history", null, null);
            } finally {
                db.close();
            }
        } catch (SQLiteException sqle) {
            Log.w(TAG, "Error while opening database", sqle);
        }
    }
}
