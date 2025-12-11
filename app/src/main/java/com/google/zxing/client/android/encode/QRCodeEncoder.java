package com.google.zxing.client.android.encode;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.PhoneNumberUtils;
import android.util.Log;
import com.es.nuk.ibabyview.R;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.client.android.Contents;
import com.google.zxing.client.android.Intents;
import com.google.zxing.client.result.AddressBookParsedResult;
import com.google.zxing.client.result.ParsedResult;
import com.google.zxing.client.result.ResultParser;
import com.google.zxing.common.BitMatrix;
import java.io.IOException;
import java.io.InputStream;
import java.util.Hashtable;

/* loaded from: classes.dex */
final class QRCodeEncoder {
    private static final int BLACK = -16777216;
    private static final String TAG = QRCodeEncoder.class.getSimpleName();
    private static final int WHITE = -1;
    private final Activity activity;
    private String contents;
    private final int dimension;
    private String displayContents;
    private BarcodeFormat format;
    private String title;

    QRCodeEncoder(Activity activity, Intent intent, int dimension) {
        this.activity = activity;
        if (intent == null) {
            throw new IllegalArgumentException("No valid data to encode.");
        }
        String action = intent.getAction();
        if (action.equals(Intents.Encode.ACTION)) {
            if (!encodeContentsFromZXingIntent(intent)) {
                throw new IllegalArgumentException("No valid data to encode.");
            }
        } else if (action.equals("android.intent.action.SEND") && !encodeContentsFromShareIntent(intent)) {
            throw new IllegalArgumentException("No valid data to encode.");
        }
        this.dimension = dimension;
    }

    public String getContents() {
        return this.contents;
    }

    public String getDisplayContents() {
        return this.displayContents;
    }

    public String getTitle() {
        return this.title;
    }

    private boolean encodeContentsFromZXingIntent(Intent intent) {
        String formatString = intent.getStringExtra(Intents.Encode.FORMAT);
        try {
            this.format = BarcodeFormat.valueOf(formatString);
        } catch (IllegalArgumentException e) {
            this.format = null;
        }
        if (this.format == null || BarcodeFormat.QR_CODE.equals(this.format)) {
            String type = intent.getStringExtra(Intents.Encode.TYPE);
            if (type == null || type.length() == 0) {
                return false;
            }
            this.format = BarcodeFormat.QR_CODE;
            encodeQRCodeContents(intent, type);
        } else {
            String data = intent.getStringExtra(Intents.Encode.DATA);
            if (data != null && data.length() > 0) {
                this.contents = data;
                this.displayContents = data;
                this.title = this.activity.getString(R.string.contents_text);
            }
        }
        return this.contents != null && this.contents.length() > 0;
    }

    private boolean encodeContentsFromShareIntent(Intent intent) {
        if (intent.hasExtra("android.intent.extra.TEXT")) {
            return encodeContentsFromShareIntentPlainText(intent);
        } else {
            try {
                return encodeContentsFromShareIntentDefault(intent);
            } catch (java.io.IOException e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    private boolean encodeContentsFromShareIntentPlainText(Intent intent) {
        this.contents = intent.getStringExtra("android.intent.extra.TEXT");
        if (this.contents == null) {
            return false;
        }
        this.contents = this.contents.trim();
        if (this.contents.length() == 0) {
            return false;
        }
        this.format = BarcodeFormat.QR_CODE;
        if (intent.hasExtra("android.intent.extra.SUBJECT")) {
            this.displayContents = intent.getStringExtra("android.intent.extra.SUBJECT");
        } else if (intent.hasExtra("android.intent.extra.TITLE")) {
            this.displayContents = intent.getStringExtra("android.intent.extra.TITLE");
        } else {
            this.displayContents = this.contents;
        }
        this.title = this.activity.getString(R.string.contents_text);
        return true;
    }

    private boolean encodeContentsFromShareIntentDefault(Intent intent) throws IOException {
        boolean z = false;
        this.format = BarcodeFormat.QR_CODE;
        try {
            Uri uri = (Uri) intent.getExtras().getParcelable("android.intent.extra.STREAM");
            InputStream stream = this.activity.getContentResolver().openInputStream(uri);
            int length = stream.available();
            if (length <= 0) {
                Log.w(TAG, "Content stream is empty");
            } else {
                byte[] vcard = new byte[length];
                int bytesRead = stream.read(vcard, 0, length);
                if (bytesRead < length) {
                    Log.w(TAG, "Unable to fully read available bytes from content stream");
                } else {
                    String vcardString = new String(vcard, 0, bytesRead, "UTF-8");
                    Log.d(TAG, "Encoding share intent content:");
                    Log.d(TAG, vcardString);
                    Result result = new Result(vcardString, vcard, null, BarcodeFormat.QR_CODE);
                    ParsedResult parsedResult = ResultParser.parseResult(result);
                    if (!(parsedResult instanceof AddressBookParsedResult)) {
                        Log.d(TAG, "Result was not an address");
                    } else if (!encodeQRCodeContents((AddressBookParsedResult) parsedResult)) {
                        Log.d(TAG, "Unable to encode contents");
                    } else if (this.contents != null && this.contents.length() > 0) {
                        z = true;
                    }
                }
            }
        } catch (IOException e) {
            Log.w(TAG, e);
        } catch (NullPointerException e2) {
            Log.w(TAG, e2);
        }
        return z;
    }

    private void encodeQRCodeContents(Intent intent, String type) {
        Bundle bundle;
        if (type.equals(Contents.Type.TEXT)) {
            String data = intent.getStringExtra(Intents.Encode.DATA);
            if (data != null && data.length() > 0) {
                this.contents = data;
                this.displayContents = data;
                this.title = this.activity.getString(R.string.contents_text);
                return;
            }
            return;
        }
        if (type.equals(Contents.Type.EMAIL)) {
            String data2 = trim(intent.getStringExtra(Intents.Encode.DATA));
            if (data2 != null) {
                this.contents = "mailto:" + data2;
                this.displayContents = data2;
                this.title = this.activity.getString(R.string.contents_email);
                return;
            }
            return;
        }
        if (type.equals(Contents.Type.PHONE)) {
            String data3 = trim(intent.getStringExtra(Intents.Encode.DATA));
            if (data3 != null) {
                this.contents = "tel:" + data3;
                this.displayContents = PhoneNumberUtils.formatNumber(data3);
                this.title = this.activity.getString(R.string.contents_phone);
                return;
            }
            return;
        }
        if (type.equals(Contents.Type.SMS)) {
            String data4 = trim(intent.getStringExtra(Intents.Encode.DATA));
            if (data4 != null) {
                this.contents = "sms:" + data4;
                this.displayContents = PhoneNumberUtils.formatNumber(data4);
                this.title = this.activity.getString(R.string.contents_sms);
                return;
            }
            return;
        }
        if (type.equals(Contents.Type.CONTACT)) {
            Bundle bundle2 = intent.getBundleExtra(Intents.Encode.DATA);
            if (bundle2 != null) {
                StringBuilder newContents = new StringBuilder(100);
                StringBuilder newDisplayContents = new StringBuilder(100);
                newContents.append("MECARD:");
                String name = trim(bundle2.getString("name"));
                if (name != null) {
                    newContents.append("N:").append(escapeMECARD(name)).append(';');
                    newDisplayContents.append(name);
                }
                String address = trim(bundle2.getString("postal"));
                if (address != null) {
                    newContents.append("ADR:").append(escapeMECARD(address)).append(';');
                    newDisplayContents.append('\n').append(address);
                }
                for (int x = 0; x < Contents.PHONE_KEYS.length; x++) {
                    String phone = trim(bundle2.getString(Contents.PHONE_KEYS[x]));
                    if (phone != null) {
                        newContents.append("TEL:").append(escapeMECARD(phone)).append(';');
                        newDisplayContents.append('\n').append(PhoneNumberUtils.formatNumber(phone));
                    }
                }
                for (int x2 = 0; x2 < Contents.EMAIL_KEYS.length; x2++) {
                    String email = trim(bundle2.getString(Contents.EMAIL_KEYS[x2]));
                    if (email != null) {
                        newContents.append("EMAIL:").append(escapeMECARD(email)).append(';');
                        newDisplayContents.append('\n').append(email);
                    }
                }
                if (newDisplayContents.length() > 0) {
                    newContents.append(';');
                    this.contents = newContents.toString();
                    this.displayContents = newDisplayContents.toString();
                    this.title = this.activity.getString(R.string.contents_contact);
                    return;
                }
                this.contents = null;
                this.displayContents = null;
                return;
            }
            return;
        }
        if (type.equals(Contents.Type.LOCATION) && (bundle = intent.getBundleExtra(Intents.Encode.DATA)) != null) {
            float latitude = bundle.getFloat("LAT", Float.MAX_VALUE);
            float longitude = bundle.getFloat("LONG", Float.MAX_VALUE);
            if (latitude != Float.MAX_VALUE && longitude != Float.MAX_VALUE) {
                this.contents = "geo:" + latitude + ',' + longitude;
                this.displayContents = String.valueOf(latitude) + "," + longitude;
                this.title = this.activity.getString(R.string.contents_location);
            }
        }
    }

    private boolean encodeQRCodeContents(AddressBookParsedResult contact) {
        String name;
        StringBuilder newContents = new StringBuilder(100);
        StringBuilder newDisplayContents = new StringBuilder(100);
        newContents.append("MECARD:");
        String[] names = contact.getNames();
        if (names != null && names.length > 0 && (name = trim(names[0])) != null) {
            newContents.append("N:").append(escapeMECARD(name)).append(';');
            newDisplayContents.append(name);
        }
        String[] addresses = contact.getAddresses();
        if (addresses != null) {
            for (String str : addresses) {
                String address = trim(str);
                if (address != null) {
                    newContents.append("ADR:").append(escapeMECARD(address)).append(';');
                    newDisplayContents.append('\n').append(address);
                }
            }
        }
        String[] phoneNumbers = contact.getPhoneNumbers();
        if (phoneNumbers != null) {
            for (String str2 : phoneNumbers) {
                String phone = trim(str2);
                if (phone != null) {
                    newContents.append("TEL:").append(escapeMECARD(phone)).append(';');
                    newDisplayContents.append('\n').append(PhoneNumberUtils.formatNumber(phone));
                }
            }
        }
        String[] emails = contact.getEmails();
        if (emails != null) {
            for (String str3 : emails) {
                String email = trim(str3);
                if (email != null) {
                    newContents.append("EMAIL:").append(escapeMECARD(email)).append(';');
                    newDisplayContents.append('\n').append(email);
                }
            }
        }
        String url = trim(contact.getURL());
        if (url != null) {
            newContents.append("URL:").append(escapeMECARD(url)).append(';');
            newDisplayContents.append('\n').append(url);
        }
        if (newDisplayContents.length() > 0) {
            newContents.append(';');
            this.contents = newContents.toString();
            this.displayContents = newDisplayContents.toString();
            this.title = this.activity.getString(R.string.contents_contact);
            return true;
        }
        this.contents = null;
        this.displayContents = null;
        return false;
    }

    Bitmap encodeAsBitmap() throws WriterException {
        Hashtable<EncodeHintType, Object> hints = null;
        String encoding = guessAppropriateEncoding(this.contents);
        if (encoding != null) {
            hints = new Hashtable<>(2);
            hints.put(EncodeHintType.CHARACTER_SET, encoding);
        }
        MultiFormatWriter writer = new MultiFormatWriter();
        BitMatrix result = writer.encode(this.contents, this.format, this.dimension, this.dimension, hints);
        int width = result.getWidth();
        int height = result.getHeight();
        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            int offset = y * width;
            for (int x = 0; x < width; x++) {
                pixels[offset + x] = result.get(x, y) ? BLACK : -1;
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

    private static String guessAppropriateEncoding(CharSequence contents) {
        for (int i = 0; i < contents.length(); i++) {
            if (contents.charAt(i) > 255) {
                return "UTF-8";
            }
        }
        return null;
    }

    private static String trim(String s) {
        if (s == null) {
            return null;
        }
        String s2 = s.trim();
        if (s2.length() == 0) {
            s2 = null;
        }
        return s2;
    }

    private static String escapeMECARD(String input) {
        if (input == null) {
            return input;
        }
        if (input.indexOf(58) >= 0 || input.indexOf(59) >= 0) {
            int length = input.length();
            StringBuilder result = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                char c = input.charAt(i);
                if (c == ':' || c == ';') {
                    result.append('\\');
                }
                result.append(c);
            }
            return result.toString();
        }
        return input;
    }
}
