package com.google.zxing.client.android.encode;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import com.es.nuk.ibabyview.R;
import com.google.zxing.WriterException;
import com.google.zxing.client.android.FinishListener;
import com.google.zxing.client.android.Intents;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

/* loaded from: classes.dex */
public final class EncodeActivity extends Activity {
    private static final int MAX_BARCODE_FILENAME_LENGTH = 24;
    private static final String TAG = EncodeActivity.class.getSimpleName();
    private QRCodeEncoder qrCodeEncoder;

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        Intent intent = getIntent();
        if (intent != null) {
            String action = intent.getAction();
            if (action.equals(Intents.Encode.ACTION) || action.equals("android.intent.action.SEND")) {
                setContentView(R.layout.encode);
                return;
            }
        }
        finish();
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        menu.add(0, 1, 0, R.string.menu_share).setIcon(android.R.drawable.ic_menu_share);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (this.qrCodeEncoder == null) {
            Log.w(TAG, "No existing barcode to send?");
            return true;
        }
        String contents = this.qrCodeEncoder.getContents();
        try {
            Bitmap bitmap = this.qrCodeEncoder.encodeAsBitmap();
            File bsRoot = new File(Environment.getExternalStorageDirectory(), "BarcodeScanner");
            File barcodesRoot = new File(bsRoot, "Barcodes");
            if (!barcodesRoot.exists() && !barcodesRoot.mkdirs()) {
                Log.w(TAG, "Couldn't make dir " + barcodesRoot);
                showErrorMessage(R.string.msg_unmount_usb);
                return true;
            }
            File barcodeFile = new File(barcodesRoot, ((Object) makeBarcodeFileName(contents)) + ".png");
            barcodeFile.delete();
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(barcodeFile);
                bitmap.compress(Bitmap.CompressFormat.PNG, 0, fos);
                Intent intent = new Intent("android.intent.action.SEND", Uri.parse("mailto:"));
                intent.putExtra("android.intent.extra.SUBJECT", String.valueOf(getString(R.string.app_name)) + " - " + this.qrCodeEncoder.getTitle());
                intent.putExtra("android.intent.extra.TEXT", this.qrCodeEncoder.getContents());
                intent.putExtra("android.intent.extra.STREAM", Uri.parse("file://" + barcodeFile.getAbsolutePath()));
                intent.setType("image/png");
                intent.addFlags(524288);
                startActivity(Intent.createChooser(intent, null));
            } catch (FileNotFoundException fnfe) {
                Log.w(TAG, "Couldn't access file " + barcodeFile + " due to " + fnfe);
                showErrorMessage(R.string.msg_unmount_usb);
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException e) {
                    }
                }
            }
            return true;
        } catch (WriterException we) {
            Log.w(TAG, we);
            return true;
        }
    }

    private static CharSequence makeBarcodeFileName(CharSequence contents) {
        int fileNameLength = Math.min(MAX_BARCODE_FILENAME_LENGTH, contents.length());
        StringBuilder fileName = new StringBuilder(fileNameLength);
        for (int i = 0; i < fileNameLength; i++) {
            char c = contents.charAt(i);
            if ((c >= 'A' && c <= 'Z') || ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))) {
                fileName.append(c);
            } else {
                fileName.append('_');
            }
        }
        return fileName;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        WindowManager manager = (WindowManager) getSystemService("window");
        Display display = manager.getDefaultDisplay();
        int width = display.getWidth();
        int height = display.getHeight();
        int smallerDimension = width < height ? width : height;
        int smallerDimension2 = (smallerDimension * 7) / 8;
        Intent intent = getIntent();
        try {
            this.qrCodeEncoder = new QRCodeEncoder(this, intent, smallerDimension2);
            setTitle(String.valueOf(getString(R.string.app_name)) + " - " + this.qrCodeEncoder.getTitle());
            Bitmap bitmap = this.qrCodeEncoder.encodeAsBitmap();
            ImageView view = (ImageView) findViewById(R.id.image_view);
            view.setImageBitmap(bitmap);
            TextView contents = (TextView) findViewById(R.id.contents_text_view);
            contents.setText(this.qrCodeEncoder.getDisplayContents());
        } catch (WriterException e) {
            Log.e(TAG, "Could not encode barcode", e);
            showErrorMessage(R.string.msg_encode_contents_failed);
            this.qrCodeEncoder = null;
        } catch (IllegalArgumentException e2) {
            Log.e(TAG, "Could not encode barcode", e2);
            showErrorMessage(R.string.msg_encode_contents_failed);
            this.qrCodeEncoder = null;
        }
    }

    private void showErrorMessage(int message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(message);
        builder.setPositiveButton(R.string.button_ok, new FinishListener(this));
        builder.setOnCancelListener(new FinishListener(this));
        builder.show();
    }
}
