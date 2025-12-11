package com.google.zxing.client.result;

import com.google.zxing.Result;

/* loaded from: classes.dex */
final class URLTOResultParser {
    private URLTOResultParser() {
    }

    public static URIParsedResult parse(Result result) {
        int titleEnd;
        String rawText = result.getText();
        if (rawText == null) {
            return null;
        }
        if ((!rawText.startsWith("urlto:") && !rawText.startsWith("URLTO:")) || (titleEnd = rawText.indexOf(58, 6)) < 0) {
            return null;
        }
        String title = titleEnd > 6 ? rawText.substring(6, titleEnd) : null;
        String uri = rawText.substring(titleEnd + 1);
        return new URIParsedResult(uri, title);
    }
}
