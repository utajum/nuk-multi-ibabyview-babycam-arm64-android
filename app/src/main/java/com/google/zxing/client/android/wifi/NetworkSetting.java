package com.google.zxing.client.android.wifi;

import com.google.zxing.client.android.wifi.WifiActivity;

/* loaded from: classes.dex */
final class NetworkSetting {
    private final WifiActivity.NetworkType networkType;
    private final String password;
    private final String ssid;

    NetworkSetting(String ssid, String password, WifiActivity.NetworkType networkType) {
        this.ssid = ssid;
        this.password = password;
        this.networkType = networkType;
    }

    WifiActivity.NetworkType getNetworkType() {
        return this.networkType;
    }

    String getPassword() {
        return this.password;
    }

    String getSsid() {
        return this.ssid;
    }
}
