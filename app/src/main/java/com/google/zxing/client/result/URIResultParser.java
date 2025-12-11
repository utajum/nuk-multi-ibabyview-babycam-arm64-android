package com.google.zxing.client.result;

import com.google.zxing.Result;

/* loaded from: classes.dex */
final class URIResultParser extends ResultParser {
    private URIResultParser() {
    }

    public static URIParsedResult parse(Result result) {
        String rawText = result.getText();
        if (rawText != null && rawText.startsWith("URL:")) {
            rawText = rawText.substring(4);
        }
        if (rawText != null) {
            rawText = rawText.trim();
        }
        if (isBasicallyValidURI(rawText)) {
            return new URIParsedResult(rawText, null);
        }
        return null;
    }

    static boolean isBasicallyValidURI(String uri) {
        int period;
        if (uri == null || uri.indexOf(32) >= 0 || uri.indexOf(10) >= 0 || (period = uri.indexOf(46)) >= uri.length() - 2) {
            return false;
        }
        int colon = uri.indexOf(58);
        if (period < 0 && colon < 0) {
            return false;
        }
        if (colon >= 0) {
            if (period < 0 || period > colon) {
                for (int i = 0; i < colon; i++) {
                    char c = uri.charAt(i);
                    if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z')) {
                        return false;
                    }
                }
            } else {
                if (colon >= uri.length() - 2) {
                    return false;
                }
                for (int i2 = colon + 1; i2 < colon + 3; i2++) {
                    char c2 = uri.charAt(i2);
                    if (c2 < '0' || c2 > '9') {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
