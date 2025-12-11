package com.google.zxing.client.result;

import com.google.zxing.Result;

/* loaded from: classes.dex */
final class TelResultParser extends ResultParser {
    private TelResultParser() {
    }

    public static TelParsedResult parse(Result result) {
        String rawText = result.getText();
        if (rawText == null || !(rawText.startsWith("tel:") || rawText.startsWith("TEL:"))) {
            return null;
        }
        String telURI = rawText.startsWith("TEL:") ? new StringBuffer().append("tel:").append(rawText.substring(4)).toString() : rawText;
        int queryStart = rawText.indexOf(63, 4);
        String number = queryStart < 0 ? rawText.substring(4) : rawText.substring(4, queryStart);
        return new TelParsedResult(number, telURI, null);
    }
}
