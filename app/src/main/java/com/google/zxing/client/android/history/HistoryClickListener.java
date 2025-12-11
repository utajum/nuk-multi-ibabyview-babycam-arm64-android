package com.google.zxing.client.android.history;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Message;
import com.es.nuk.ibabyview.R;
import com.google.zxing.Result;
import com.google.zxing.client.android.CaptureActivity;
import java.util.List;

/* loaded from: classes.dex */
final class HistoryClickListener implements DialogInterface.OnClickListener {
    private final CaptureActivity activity;
    private final HistoryManager historyManager;
    private final List<Result> items;

    HistoryClickListener(HistoryManager historyManager, CaptureActivity activity, List<Result> items) {
        this.historyManager = historyManager;
        this.activity = activity;
        this.items = items;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) throws Resources.NotFoundException {
        if (i == this.items.size()) {
            CharSequence history = this.historyManager.buildHistory();
            Uri historyFile = HistoryManager.saveHistory(history.toString());
            if (historyFile == null) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this.activity);
                builder.setMessage(R.string.msg_unmount_usb);
                builder.setPositiveButton(R.string.button_ok, (DialogInterface.OnClickListener) null);
                builder.show();
                return;
            }
            Intent intent = new Intent("android.intent.action.SEND", Uri.parse("mailto:"));
            intent.addFlags(524288);
            String subject = this.activity.getResources().getString(R.string.history_email_title);
            intent.putExtra("android.intent.extra.SUBJECT", subject);
            intent.putExtra("android.intent.extra.TEXT", subject);
            intent.putExtra("android.intent.extra.STREAM", historyFile);
            intent.setType("text/csv");
            this.activity.startActivity(intent);
            return;
        }
        if (i == this.items.size() + 1) {
            this.historyManager.clearHistory();
            return;
        }
        Result result = this.items.get(i);
        Message message = Message.obtain(this.activity.getHandler(), R.id.decode_succeeded, result);
        message.sendToTarget();
    }
}
