package com.google.zxing.client.android.result;

import android.app.Activity;
import com.es.nuk.ibabyview.R;
import com.google.zxing.client.result.ParsedResult;
import com.google.zxing.client.result.WifiParsedResult;

/* loaded from: classes.dex */
public final class WifiResultHandler extends ResultHandler {
    private final Activity parent;

    public WifiResultHandler(Activity activity, ParsedResult result) {
        super(activity, result);
        this.parent = activity;
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonCount() {
        return 1;
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getButtonText(int index) {
        if (index == 0) {
            return R.string.button_wifi;
        }
        throw new ArrayIndexOutOfBoundsException();
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public void handleButtonPress(int index) {
        WifiParsedResult wifiResult = (WifiParsedResult) getResult();
        if (index == 0) {
            wifiConnect(wifiResult);
        }
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public CharSequence getDisplayContents() {
        WifiParsedResult wifiResult = (WifiParsedResult) getResult();
        StringBuffer contents = new StringBuffer(50);
        String wifiLabel = this.parent.getString(R.string.wifi_ssid_label);
        ParsedResult.maybeAppend(String.valueOf(wifiLabel) + '\n' + wifiResult.getSsid(), contents);
        String typeLabel = this.parent.getString(R.string.wifi_type_label);
        ParsedResult.maybeAppend(String.valueOf(typeLabel) + '\n' + wifiResult.getNetworkEncryption(), contents);
        return contents.toString();
    }

    @Override // com.google.zxing.client.android.result.ResultHandler
    public int getDisplayTitle() {
        return R.string.result_wifi;
    }
}
