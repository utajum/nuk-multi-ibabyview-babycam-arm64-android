package com.google.zxing.client.android.share;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Contacts;
import android.text.ClipboardManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.android.Contents;
import com.google.zxing.client.android.Intents;

/* loaded from: classes.dex */
public final class ShareActivity extends Activity {
    private static final int METHODS_DATA_COLUMN = 2;
    private static final int METHODS_KIND_COLUMN = 1;
    private static final int PHONES_NUMBER_COLUMN = 1;
    private static final int PICK_APP = 2;
    private static final int PICK_BOOKMARK = 0;
    private static final int PICK_CONTACT = 1;
    private Button clipboardButton;
    private static final String TAG = ShareActivity.class.getSimpleName();
    private static final String[] METHODS_PROJECTION = {"_id", "kind", "data"};
    private static final String[] PHONES_PROJECTION = {"_id", "number"};
    private final View.OnClickListener contactListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.share.ShareActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            Intent intent = new Intent("android.intent.action.PICK", Contacts.People.CONTENT_URI);
            intent.addFlags(524288);
            ShareActivity.this.startActivityForResult(intent, 1);
        }
    };
    private final View.OnClickListener bookmarkListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.share.ShareActivity.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            Intent intent = new Intent("android.intent.action.PICK");
            intent.addFlags(524288);
            intent.setClassName(ShareActivity.this, BookmarkPickerActivity.class.getName());
            ShareActivity.this.startActivityForResult(intent, 0);
        }
    };
    private final View.OnClickListener appListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.share.ShareActivity.3
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            Intent intent = new Intent("android.intent.action.PICK");
            intent.addFlags(524288);
            intent.setClassName(ShareActivity.this, AppPickerActivity.class.getName());
            ShareActivity.this.startActivityForResult(intent, 2);
        }
    };
    private final View.OnClickListener clipboardListener = new View.OnClickListener() { // from class: com.google.zxing.client.android.share.ShareActivity.4
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            ClipboardManager clipboard = (ClipboardManager) ShareActivity.this.getSystemService("clipboard");
            if (!clipboard.hasText()) {
                return;
            }
            ShareActivity.this.launchSearch(clipboard.getText().toString());
        }
    };
    private final View.OnKeyListener textListener = new View.OnKeyListener() { // from class: com.google.zxing.client.android.share.ShareActivity.5
        @Override // android.view.View.OnKeyListener
        public boolean onKey(View view, int keyCode, KeyEvent event) {
            if (keyCode != 66 || event.getAction() != 0) {
                return false;
            }
            String text = ((TextView) view).getText().toString();
            if (text != null && text.length() > 0) {
                ShareActivity.this.launchSearch(text);
            }
            return true;
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public void launchSearch(String text) {
        Intent intent = new Intent(Intents.Encode.ACTION);
        intent.addFlags(524288);
        intent.putExtra(Intents.Encode.TYPE, Contents.Type.TEXT);
        intent.putExtra(Intents.Encode.DATA, text);
        intent.putExtra(Intents.Encode.FORMAT, BarcodeFormat.QR_CODE.toString());
        startActivity(intent);
    }

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        setContentView(R.layout.share);
        findViewById(R.id.share_contact_button).setOnClickListener(this.contactListener);
        findViewById(R.id.share_bookmark_button).setOnClickListener(this.bookmarkListener);
        findViewById(R.id.share_app_button).setOnClickListener(this.appListener);
        this.clipboardButton = (Button) findViewById(R.id.share_clipboard_button);
        this.clipboardButton.setOnClickListener(this.clipboardListener);
        findViewById(R.id.share_text_view).setOnKeyListener(this.textListener);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        ClipboardManager clipboard = (ClipboardManager) getSystemService("clipboard");
        if (clipboard.hasText()) {
            this.clipboardButton.setEnabled(true);
            this.clipboardButton.setText(R.string.button_share_clipboard);
        } else {
            this.clipboardButton.setEnabled(false);
            this.clipboardButton.setText(R.string.button_clipboard_empty);
        }
    }

    @Override // android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        if (resultCode == -1) {
            switch (requestCode) {
                case 0:
                case 2:
                    showTextAsBarcode(intent.getStringExtra("url"));
                    break;
                case 1:
                    showContactAsBarcode(intent.getData());
                    break;
            }
        }
    }

    private void showTextAsBarcode(String text) {
        Log.i(TAG, "Showing text as barcode: " + text);
        if (text != null) {
            Intent intent = new Intent(Intents.Encode.ACTION);
            intent.addFlags(524288);
            intent.putExtra(Intents.Encode.TYPE, Contents.Type.TEXT);
            intent.putExtra(Intents.Encode.DATA, text);
            intent.putExtra(Intents.Encode.FORMAT, BarcodeFormat.QR_CODE.toString());
            startActivity(intent);
        }
    }

    private void showContactAsBarcode(Uri contactUri) {
        Log.i(TAG, "Showing contact URI as barcode: " + contactUri);
        if (contactUri != null) {
            ContentResolver resolver = getContentResolver();
            try {
                Cursor contactCursor = resolver.query(contactUri, null, null, null, null);
                Bundle bundle = new Bundle();
                if (contactCursor != null && contactCursor.moveToFirst()) {
                    int nameColumn = contactCursor.getColumnIndex("name");
                    if (nameColumn >= 0) {
                        String name = contactCursor.getString(nameColumn);
                        if (name != null && name.length() > 0) {
                            bundle.putString("name", massageContactData(name));
                        }
                    } else {
                        Log.w(TAG, "Unable to find column? name");
                    }
                    contactCursor.close();
                    Uri phonesUri = Uri.withAppendedPath(contactUri, "phones");
                    Cursor phonesCursor = resolver.query(phonesUri, PHONES_PROJECTION, null, null, null);
                    if (phonesCursor != null) {
                        int foundPhone = 0;
                        while (phonesCursor.moveToNext()) {
                            String number = phonesCursor.getString(1);
                            if (foundPhone < Contents.PHONE_KEYS.length) {
                                bundle.putString(Contents.PHONE_KEYS[foundPhone], massageContactData(number));
                                foundPhone++;
                            }
                        }
                        phonesCursor.close();
                    }
                    Uri methodsUri = Uri.withAppendedPath(contactUri, "contact_methods");
                    Cursor methodsCursor = resolver.query(methodsUri, METHODS_PROJECTION, null, null, null);
                    if (methodsCursor != null) {
                        int foundEmail = 0;
                        boolean foundPostal = false;
                        while (methodsCursor.moveToNext()) {
                            int kind = methodsCursor.getInt(1);
                            String data = methodsCursor.getString(2);
                            switch (kind) {
                                case 1:
                                    if (foundEmail >= Contents.EMAIL_KEYS.length) {
                                        break;
                                    } else {
                                        bundle.putString(Contents.EMAIL_KEYS[foundEmail], massageContactData(data));
                                        foundEmail++;
                                        break;
                                    }
                                case 2:
                                    if (!foundPostal) {
                                        bundle.putString("postal", massageContactData(data));
                                        foundPostal = true;
                                        break;
                                    } else {
                                        break;
                                    }
                            }
                        }
                        methodsCursor.close();
                    }
                    Intent intent = new Intent(Intents.Encode.ACTION);
                    intent.addFlags(524288);
                    intent.putExtra(Intents.Encode.TYPE, Contents.Type.CONTACT);
                    intent.putExtra(Intents.Encode.DATA, bundle);
                    intent.putExtra(Intents.Encode.FORMAT, BarcodeFormat.QR_CODE.toString());
                    Log.i(TAG, "Sending bundle for encoding: " + bundle);
                    startActivity(intent);
                }
            } catch (IllegalArgumentException e) {
            }
        }
    }

    private static String massageContactData(String data) {
        if (data.indexOf(10) >= 0) {
            data = data.replace("\n", " ");
        }
        if (data.indexOf(13) >= 0) {
            return data.replace("\r", " ");
        }
        return data;
    }
}
