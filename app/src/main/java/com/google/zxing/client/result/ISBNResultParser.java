package com.google.zxing.client.result;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.Result;

/* loaded from: classes.dex */
public class ISBNResultParser extends ResultParser {
    private ISBNResultParser() {
    }

    public static ISBNParsedResult parse(Result result) {
        String rawText;
        BarcodeFormat format = result.getBarcodeFormat();
        if (!BarcodeFormat.EAN_13.equals(format) || (rawText = result.getText()) == null) {
            return null;
        }
        int length = rawText.length();
        if (length != 13) {
            return null;
        }
        if (rawText.startsWith("978") || rawText.startsWith("979")) {
            return new ISBNParsedResult(rawText);
        }
        return null;
    }
}
