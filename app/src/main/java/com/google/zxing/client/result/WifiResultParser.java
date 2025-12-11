package com.google.zxing.client.result;

import com.google.zxing.Result;

/* loaded from: classes.dex */
final class WifiResultParser extends ResultParser {
    private WifiResultParser() {
    }

    public static WifiParsedResult parse(Result result) {
        String rawText = result.getText();
        if (rawText == null || !rawText.startsWith("WIFI:")) {
            return null;
        }
        String ssid = matchSinglePrefixedField("S:", rawText, ';', false);
        String pass = matchSinglePrefixedField("P:", rawText, ';', false);
        String type = matchSinglePrefixedField("T:", rawText, ';', false);
        return new WifiParsedResult(type, ssid, pass);
    }
}
